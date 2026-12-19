package art.arcane.auramindex.client.jei;

import art.arcane.auramindex.join.JeiCatalogData;
import art.arcane.auramindex.join.JeiPluginData;
import art.arcane.auramindex.join.JeiDisplayData;
import art.arcane.auramindex.mixin.jei.JeiResearchAccess;
import art.arcane.auramindex.mixin.jei.JeiLevelAccess;
import cofh.thermal.lib.util.ThermalRecipeManagers;
import com.electronwill.nightconfig.toml.TomlParser;
import com.mojang.logging.LogUtils;
import mekanism.common.config.IMekanismConfig;
import mekanism.common.config.MekanismConfig;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import mezz.jei.common.Internal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientRegistryLayer;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.stats.StatsCounter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.nikdo53.tinymultiblocklib.client.FakeClientLevel;

import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public final class JeiPreload {
    private static volatile Runnable registration;
    private static volatile Thread registering;
    private static ClientPacketListener context;
    private static boolean ready;

    private JeiPreload() { }

    public static void register(Runnable starter) {
        registration = starter;
    }

    public static ClientPacketListener connection() {
        return registering() ? context : null;
    }

    public static boolean registering() {
        return registering == Thread.currentThread();
    }

    public static boolean ready() {
        return ready;
    }

    public static void start(Minecraft client) {
        Runnable starter = registration;
        if (starter == null || System.getProperty("auram.jei.export") != null) return;
        registration = null;
        var directory = FMLPaths.CONFIGDIR.get().resolve("auram/jei");
        long start = System.nanoTime();
        try {
            var manifest = JeiIndexStorage.read(directory);
            LogUtils.getLogger().info("Loading Auram JEI build {} before title / quick play", manifest.version());
            FriendlyByteBuf buffer;
            try (var input = manifest.open(directory)) {
                buffer = JeiCatalogData.open(input);
            }
            try {
                load(client, starter, buffer);
            } finally {
                buffer.release();
            }
        } catch (Exception | LinkageError failure) {
            throw new IllegalStateException("Could not load Auram JEI data from " + directory + ". Repair the pack in the launcher and restart.", failure);
        }
        ready = true;
        LogUtils.getLogger().info("Auram JEI catalog ready in {} ms", (System.nanoTime() - start) / 1_000_000);
    }

    public static void registerForExport() {
        registration.run();
        registration = null;
    }

    private static void enableItemCapabilities(List<Runnable> restore) throws IOException {
        for (var config : List.<IMekanismConfig>of(MekanismConfig.gear, MekanismConfig.general, MekanismConfig.storage,
                MekanismConfig.tiers, MekanismConfig.usage, MekanismGeneratorsConfig.gear, MekanismGeneratorsConfig.generators,
                MekanismGeneratorsConfig.storageConfig)) {
            if (config.isLoaded()) continue;
            var spec = config.getConfigSpec();
            restore.add(() -> {
                spec.acceptConfig(null);
                config.clearCache(true);
            });
            var file = FMLPaths.CONFIGDIR.get().resolve("Mekanism").resolve(config.getFileName() + ".toml");
            spec.acceptConfig(new TomlParser().parse(Files.readString(file)));
        }
    }

    private static void load(Minecraft client, Runnable starter, FriendlyByteBuf buffer) throws Exception {
        var access = ClientRegistryLayer.createRegistryAccess().replaceFrom(ClientRegistryLayer.REMOTE,
                JeiCatalogData.registries(buffer)).compositeAccess();
        var restore = new ArrayList<Runnable>();
        var previous = client.level;
        var previousPlayer = client.player;
        var previousMode = client.gameMode;
        var previousPreview = FakeClientLevel.INSTANCE;
        try {
            registering = Thread.currentThread();
            enableItemCapabilities(restore);
            JeiCatalogData.bindTags(buffer, access, restore);
            ForgeHooks.updateBurns();
            JeiPluginData.read(buffer, access);
            var listener = new ClientPacketListener(client, null, new Connection(PacketFlow.CLIENTBOUND), null,
                    client.getUser().getGameProfile(), new WorldSessionTelemetryManager(TelemetryEventSender.DISABLED, false, null, null)) {
                @Override public RegistryAccess registryAccess() { return access; }
                @Override public ClientLevel getLevel() { return client.level; }
            };
            context = listener;
            var dimension = access.registryOrThrow(Registries.DIMENSION_TYPE).getHolderOrThrow(BuiltinDimensionTypes.OVERWORLD);
            client.level = new ClientLevel(listener, new ClientLevel.ClientLevelData(Difficulty.NORMAL, false, false),
                    Level.OVERWORLD, dimension, 2, 2, client::getProfiler, client.levelRenderer, false, 0) {
                @Override public RecipeManager getRecipeManager() {
                    return registering() ? context.getRecipeManager() : client.level.getRecipeManager();
                }
                @Override public FeatureFlagSet enabledFeatures() { return net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS; }
            };
            if (FakeClientLevel.INSTANCE != null && FakeClientLevel.INSTANCE != previousPreview) {
                ((JeiLevelAccess) FakeClientLevel.INSTANCE).auram$detach(null);
                FakeClientLevel.INSTANCE = previousPreview;
            }
            client.gameMode = new MultiPlayerGameMode(client, listener);
            client.player = new LocalPlayer(client, client.level, listener, new StatsCounter(), new ClientRecipeBook(), false, false);
            JeiResearchAccess.auram$attachEmptyResearch(new AttachCapabilitiesEvent<>(Entity.class, client.player));
            listener.getRecipeManager().replaceRecipes(JeiCatalogData.recipes(buffer));
            ThermalRecipeManagers.instance().setClientRecipeManager(listener.getRecipeManager());
            ThermalRecipeManagers.instance().refreshClient();
            JeiDisplayData.install();
            starter.run();
            var filter = Internal.getJeiRuntime().getIngredientFilter();
            String saved = filter.getFilterText();
            if (!saved.isEmpty()) filter.setFilterText("");
            filter.getFilteredItemStacks();
            if (!saved.isEmpty()) {
                filter.setFilterText(saved);
                filter.getFilteredItemStacks();
            }
            JeiSessions.listen();
        } finally {
            JeiDisplayData.clear();
            FakeClientLevel.INSTANCE = previousPreview;
            if (client.level != previous) ((JeiLevelAccess) client.level).auram$detach(null);
            client.player = previousPlayer;
            client.gameMode = previousMode;
            client.level = previous;
            registering = null;
            context = null;
            ThermalRecipeManagers.instance().setClientRecipeManager(null);
            restore.forEach(Runnable::run);
            ForgeHooks.updateBurns();
        }
    }
}
