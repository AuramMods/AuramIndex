package art.arcane.auramindex.join;

import art.arcane.auramindex.client.jei.JeiPreload;
import art.arcane.adapt.client.items.ItemIndex;
import com.mojang.logging.LogUtils;
import com.aetherteam.aether.recipe.AetherRecipeSerializers;
import com.aetherteam.aether.recipe.recipes.item.AltarRepairRecipe;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryManager;

import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.zip.GZIPOutputStream;

public final class JeiCatalogData {
    private static final int FORMAT = 0x414a4307;
    private static boolean exported;

    private JeiCatalogData() { }

    static void export(TickEvent.ClientTickEvent event) {
        if (exported || event.phase != TickEvent.Phase.END) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || client.screen != null || client.getOverlay() != null
                || !client.level.hasChunkAt(client.player.blockPosition()) || ItemIndex.instance().bases().isEmpty()) return;
        exported = true;
        if (client.getSingleplayerServer() == null) throw new IllegalStateException("Export JEI from a disposable singleplayer world");
        JeiPreload.registerForExport();
        Path target = Path.of(System.getProperty("auram.jei.export")).toAbsolutePath();
        var recipes = client.level.getRecipeManager().getRecipes();
        try {
            Path stage = Files.createTempFile(target.getParent(), "catalog-", ".tmp");
            try {
                try (var output = new DataOutputStream(new GZIPOutputStream(new BufferedOutputStream(Files.newOutputStream(stage))))) {
                    write(output, client.level.registryAccess(), recipes);
                }
                Files.move(stage, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(stage);
            }
            LogUtils.getLogger().info("Exported Auram JEI catalog: {} recipes to {}", recipes.size(), target);
        } catch (IOException | ReflectiveOperationException failure) {
            throw new IllegalStateException("Failed to export Auram JEI catalog to " + target, failure);
        }
    }

    private static void write(DataOutputStream output, RegistryAccess access, Collection<Recipe<?>> recipes) throws IOException, ReflectiveOperationException {
        output.writeInt(FORMAT);
        var buffer = new CatalogBuffer(Unpooled.buffer());
        try {
            new ClientboundLoginPacket(0, false, GameType.SURVIVAL, null, Set.of(Level.OVERWORLD), access.freeze(),
                    BuiltinDimensionTypes.OVERWORLD, Level.OVERWORLD, 0, 0, 2, 2, false, true, false, false,
                    Optional.empty(), 0).write(buffer);
            var registries = access.registries().sorted(Comparator.comparing(entry -> entry.key().location())).toList();
            buffer.writeVarInt(registries.size());
            for (var entry : registries) writeTags(buffer, entry.value());
            JeiPluginData.write(buffer, access);
            JeiDisplayData.write(buffer);
            buffer.writeInt(0x454e4421);
            buffer.writeVarInt(recipes.size());
            for (var recipe : recipes.stream().sorted(Comparator.comparing(Recipe::getId)).toList()) {
                try {
                    int offset = buffer.writerIndex();
                    buffer.writeInt(0);
                    if (recipe instanceof AltarRepairRecipe repair) {
                        buffer.writeResourceLocation(AetherRecipeSerializers.REPAIRING.getId());
                        buffer.writeResourceLocation(repair.getId());
                        AetherRecipeSerializers.REPAIRING.get().toNetwork(buffer, repair);
                    } else {
                        ClientboundUpdateRecipesPacket.toNetwork(buffer, recipe);
                    }
                    buffer.setInt(offset, buffer.writerIndex() - offset - Integer.BYTES);
                } catch (RuntimeException error) {
                    throw new IOException("Cannot encode " + recipe.getId(), error);
                }
            }
            output.writeInt(buffer.readableBytes());
            buffer.readBytes(output, buffer.readableBytes());
        } finally {
            buffer.release();
        }
    }

    private static <Value> void writeTags(FriendlyByteBuf buffer, Registry<Value> registry) {
        buffer.writeResourceLocation(registry.key().location());
        var tags = registry.getTags().sorted(Comparator.comparing(pair -> pair.getFirst().location())).toList();
        buffer.writeVarInt(tags.size());
        for (var tag : tags) {
            buffer.writeResourceLocation(tag.getFirst().location());
            buffer.writeVarInt(tag.getSecond().size());
            for (var member : tag.getSecond()) buffer.writeResourceLocation(member.unwrapKey().orElseThrow().location());
        }
    }

    public static FriendlyByteBuf open(DataInputStream input) throws IOException {
        if (input.readInt() != FORMAT) throw new IOException("Unknown JEI catalog format");
        int length = input.readInt();
        if (length <= 0 || length > 512 * 1024 * 1024) throw new IOException("Invalid JEI data length");
        byte[] bytes = input.readNBytes(length);
        if (bytes.length != length || input.read() != -1) throw new IOException("Incomplete or trailing JEI data");
        return new CatalogBuffer(Unpooled.wrappedBuffer(bytes));
    }

    public static RegistryAccess.Frozen registries(FriendlyByteBuf buffer) {
        return new ClientboundLoginPacket(buffer).registryHolder();
    }

    public static void bindTags(FriendlyByteBuf buffer, RegistryAccess access, List<Runnable> restore) {
        int count = buffer.readVarInt();
        for (int index = 0; index < count; index++) {
            var name = buffer.readResourceLocation();
            bind(buffer, access.registryOrThrow(ResourceKey.createRegistryKey(name)), restore);
        }
    }

    private static <Value> void bind(FriendlyByteBuf buffer, Registry<Value> registry, List<Runnable> restore) {
        int count = buffer.readVarInt();
        if (count == 0) return;
        Map<TagKey<Value>, List<Holder<Value>>> tags = new HashMap<>();
        for (int index = 0; index < count; index++) {
            var tag = TagKey.create(registry.key(), buffer.readResourceLocation());
            tags.put(tag, buffer.readList(input -> registry.getHolderOrThrow(ResourceKey.create(registry.key(), input.readResourceLocation()))));
        }
        Map<TagKey<Value>, List<Holder<Value>>> previous = new HashMap<>();
        registry.getTags().filter(pair -> pair.getSecond().size() != 0)
                .forEach(pair -> previous.put(pair.getFirst(), pair.getSecond().stream().toList()));
        restore.add(() -> {
            registry.resetTags();
            if (!previous.isEmpty()) registry.bindTags(previous);
        });
        registry.bindTags(tags);
    }

    public static List<Recipe<?>> recipes(FriendlyByteBuf buffer) throws IOException {
        int count = buffer.readVarInt();
        if (count < 0 || count > 2_000_000) throw new IOException("Invalid JEI recipe table size");
        List<Recipe<?>> recipes = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            int length = buffer.readInt();
            int start = buffer.readerIndex();
            try {
                var recipe = ClientboundUpdateRecipesPacket.fromNetwork(buffer);
                if (buffer.readerIndex() - start != length) throw new IllegalStateException("Incorrect encoded recipe length");
                recipes.add(recipe);
            } catch (RuntimeException failure) {
                buffer.readerIndex(start);
                throw new IOException("Cannot decode " + buffer.readResourceLocation() + " recipe " + buffer.readResourceLocation(), failure);
            }
        }
        if (buffer.isReadable()) throw new IOException("Trailing JEI recipe data");
        return recipes;
    }

    public static final class CatalogBuffer extends FriendlyByteBuf {
        private int moduleNumber;

        CatalogBuffer(io.netty.buffer.ByteBuf source) { super(source); }

        @Override public FriendlyByteBuf writeNbt(CompoundTag data) {
            return super.writeNbt(data == null ? null : (CompoundTag) displayTag(data));
        }

        private Tag displayTag(Tag tag) {
            if (tag instanceof ListTag list) {
                var copy = new ListTag();
                for (var element : list) copy.add(displayTag(element));
                return copy;
            }
            if (!(tag instanceof CompoundTag compound)) return tag;
            var copy = new SortedTag();
            for (String key : compound.getAllKeys()) {
                if (key.equals("tag") && compound.getString("id").equals("minecraft:air")) continue;
                copy.put(key, displayTag(compound.get(key)));
            }
            if (copy.hasUUID("provider_id") && copy.contains("modules")) copy.putUUID("provider_id", new UUID(0, ++moduleNumber));
            if (copy.getString("adapt:703518614").startsWith("{\"created\":")) copy.putString("adapt:703518614", "{\"created\":0}");
            var color = copy.getCompound("spellColor");
            if (color.getString("type").equals("ars_nouveau:rainbow")) {
                color.putInt("r", 255);
                color.putInt("g", 1);
                color.putInt("b", 1);
            }
            return copy;
        }

        private static final class SortedTag extends CompoundTag {
            SortedTag() { super(new TreeMap<>()); }
        }

        @Override public <Value> void writeId(IdMap<Value> ids, Value entry) {
            if (ids instanceof Registry<Value> registry) writeResourceLocation(registry.getKey(entry));
            else super.writeId(ids, entry);
        }

        @Override public <Value> Value readById(IdMap<Value> ids) {
            if (ids instanceof Registry<Value> registry) return registry.getOptional(readResourceLocation()).orElseThrow();
            return super.readById(ids);
        }

        @Override public <Value> void writeRegistryId(IForgeRegistry<Value> registry, Value entry) {
            writeResourceLocation(registry.getRegistryName());
            writeRegistryIdUnsafe(registry, entry);
        }

        @Override public <Value> Value readRegistryId() {
            IForgeRegistry<Value> registry = RegistryManager.ACTIVE.getRegistry(readResourceLocation());
            return readRegistryIdUnsafe(registry);
        }

        @Override public <Value> void writeRegistryIdUnsafe(IForgeRegistry<Value> registry, Value entry) {
            writeResourceLocation(registry.getKey(entry));
        }

        @Override public void writeRegistryIdUnsafe(IForgeRegistry<?> registry, ResourceLocation name) {
            writeResourceLocation(name);
        }

        @Override public <Value> Value readRegistryIdUnsafe(IForgeRegistry<Value> registry) {
            return registry.getValue(readResourceLocation());
        }
    }
}
