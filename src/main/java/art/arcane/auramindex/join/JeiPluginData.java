package art.arcane.auramindex.join;

import blusunrize.immersiveengineering.api.multiblocks.TemplateMultiblock;
import com.blakebr0.extendedcrafting.network.message.SyncSingularitiesMessage;
import com.blakebr0.extendedcrafting.singularity.SingularityRegistry;
import com.github.minecraftschurlimods.codeclib.CodecDataManager;
import com.google.common.collect.TreeMultimap;
import com.google.gson.JsonParser;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndex;
import com.leclowndu93150.thaumaturge.content.aspect.AspectIndexHolder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.wdiscute.starcatcher.Starcatcher;
import de.melanx.jea.AdvancementInfo;
import de.melanx.jea.client.ClientAdvancements;
import dev.shadowsoffire.placebo.reload.DynamicRegistry;
import moze_intel.projecte.emc.FuelMapper;
import moze_intel.projecte.network.packets.to_client.SyncFuelMapperPKT;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.nikdo53.neobackports.datamaps.DataMapType;
import net.nikdo53.neobackports.datamaps.DataMapsManager;
import net.nikdo53.neobackports.extensions.IRegistryDataMapExtension;
import net.nikdo53.neobackports.io.networking.RegistryDataMapSyncPayload;
import net.yiran.jei_ores.client.FeaturesReciever;
import net.yiran.jei_ores.networking.packet.S2CSendBiomeInfoPacket;
import net.yiran.jei_ores.networking.packet.S2CSendFeaturesPacket;
import rbasamoyai.createbigcannons.crafting.BlockRecipesManager;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialManager;
import slimeknights.tconstruct.library.materials.definition.UpdateMaterialsPacket;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsManager;
import slimeknights.tconstruct.library.materials.stats.UpdateMaterialStatsPacket;
import slimeknights.tconstruct.library.materials.traits.MaterialTraitsManager;
import slimeknights.tconstruct.library.materials.traits.UpdateMaterialTraitsPacket;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.modifiers.UpdateModifiersPacket;
import slimeknights.tconstruct.library.tools.definition.ToolDefinitionLoader;
import slimeknights.tconstruct.library.tools.definition.ToolDefinitionData;
import slimeknights.tconstruct.library.tools.definition.UpdateToolDefinitionDataPacket;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayoutLoader;
import slimeknights.tconstruct.library.tools.layout.UpdateTinkerSlotLayoutsPacket;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class JeiPluginData {
    private static final List<String> APOTHEOSIS = List.of("enchanting_stats", "rarities", "affixes", "gems");

    private JeiPluginData() { }

    public static void write(FriendlyByteBuf buffer, RegistryAccess access) throws ReflectiveOperationException {
        var modifiers = ModifierManager.INSTANCE;
        new UpdateModifiersPacket(field(modifiers, "dynamicModifiers"), field(modifiers, "tags"),
                field(modifiers, "enchantmentMap"), field(modifiers, "enchantmentTagMap")).encode(buffer);
        MaterialRegistry materials = field(MaterialRegistry.class, "INSTANCE");
        MaterialManager definitions = field(materials, "materialManager");
        MaterialStatsManager stats = field(materials, "materialStatsManager");
        MaterialTraitsManager traits = field(materials, "materialTraitsManager");
        definitions.getUpdatePacket().encode(buffer);
        stats.getUpdatePacket().encode(buffer);
        traits.getUpdatePacket().encode(buffer);
        Map<ResourceLocation, ToolDefinitionData> tools = field(ToolDefinitionLoader.getInstance(), "dataMap");
        new UpdateToolDefinitionDataPacket(new TreeMap<>(tools)).encode(buffer);
        Map<ResourceLocation, StationSlotLayout> layouts = field(StationSlotLayoutLoader.getInstance(), "layoutMap");
        new UpdateTinkerSlotLayoutsPacket(new TreeMap<>(layouts).values()).encode(buffer);
        for (String name : APOTHEOSIS) writeRegistry(buffer, registry(name));
        writeSpells(buffer, spells());
        var ops = RegistryOps.create(NbtOps.INSTANCE, access);
        buffer.writeNbt((CompoundTag) AspectIndex.CODEC.encodeStart(ops, AspectIndexHolder.getConcrete()).getOrThrow(false, message -> {}));
        buffer.writeCollection(ClientAdvancements.getAdvancements().stream().sorted(Comparator.comparing(AdvancementInfo::getId)).toList(),
                (output, advancement) -> advancement.write(output));
        new S2CSendFeaturesPacket(new TreeMap<>(FeaturesReciever.getFeatures())).write(buffer);
        var biomes = TreeMultimap.<ResourceKey<PlacedFeature>, ResourceKey<Biome>>create(
                Comparator.comparing(ResourceKey::location), Comparator.comparing(ResourceKey::location));
        biomes.putAll(FeaturesReciever.getBiomes());
        new S2CSendBiomeInfoPacket(biomes).write(buffer);
        BlockRecipesManager.writeBuf(buffer);
        FuelMapper.getSyncPacket().encode(buffer);
        buffer.writeMap(new TreeMap<>(TemplateMultiblock.SYNCED_CLIENT_TEMPLATES), FriendlyByteBuf::writeResourceLocation,
                (output, template) -> output.writeNbt(template.save(new CompoundTag())));
        writeMaps(buffer, BuiltInRegistries.ITEM);
        writeMaps(buffer, access.registryOrThrow(Starcatcher.FISH_REGISTRY_KEY));
        SingularityRegistry.getInstance().writeToBuffer(buffer);
    }

    private static <Entry> void writeMaps(FriendlyByteBuf buffer, Registry<Entry> registry) {
        var data = new TreeMap<ResourceLocation, Map<ResourceKey<Entry>, ?>>();
        dataMaps(registry).forEach((type, entries) -> {
            if (type.networkCodec() != null) data.put(type.id(), entries);
        });
        new RegistryDataMapSyncPayload<>(registry.key(), data).write(buffer);
    }

    public static void read(FriendlyByteBuf buffer, RegistryAccess access) throws ReflectiveOperationException, IOException {
        new UpdateModifiersPacket(buffer).handleThreadsafe(null);
        new UpdateMaterialsPacket(buffer).handleThreadsafe(null);
        new UpdateMaterialStatsPacket(buffer).handleThreadsafe(null);
        new UpdateMaterialTraitsPacket(buffer).handleThreadsafe(null);
        new UpdateToolDefinitionDataPacket(buffer).handleThreadsafe(null);
        new UpdateTinkerSlotLayoutsPacket(buffer).handleThreadsafe(null);
        for (String name : APOTHEOSIS) readRegistry(buffer, registry(name));
        readSpells(buffer, spells());
        var ops = RegistryOps.create(NbtOps.INSTANCE, access);
        AspectIndexHolder.set(AspectIndex.CODEC.parse(ops, buffer.readAnySizeNbt()).getOrThrow(false, message -> {}));
        ClientAdvancements.update(new HashSet<>(buffer.readList(AdvancementInfo::read)));
        new S2CSendFeaturesPacket(buffer).handle();
        new S2CSendBiomeInfoPacket(buffer).handle();
        BlockRecipesManager.readBuf(buffer);
        SyncFuelMapperPKT.decode(buffer).handle(null);
        TemplateMultiblock.SYNCED_CLIENT_TEMPLATES.putAll(buffer.readMap(FriendlyByteBuf::readResourceLocation, input -> {
            var template = new StructureTemplate();
            template.load(access.lookupOrThrow(Registries.BLOCK), input.readNbt());
            return template;
        }));
        readMaps(buffer, BuiltInRegistries.ITEM);
        readMaps(buffer, access.registryOrThrow(Starcatcher.FISH_REGISTRY_KEY));
        var singularities = SingularityRegistry.getInstance();
        singularities.loadSingularities(new SyncSingularitiesMessage(singularities.readFromBuffer(buffer)));
        JeiDisplayData.read(buffer);
        if (buffer.readInt() != 0x454e4421) throw new IOException("Malformed JEI plugin section");
    }

    private static <Entry> void readMaps(FriendlyByteBuf buffer, Registry<Entry> registry) {
        var payload = RegistryDataMapSyncPayload.<Entry>decode(buffer);
        var maps = dataMaps(registry);
        payload.dataMaps().forEach((key, entries) -> maps.put(DataMapsManager.getDataMap(registry.key(), key), entries));
    }

    @SuppressWarnings("unchecked")
    private static <Entry> Map<DataMapType<Entry, ?>, Map<ResourceKey<Entry>, ?>> dataMaps(Registry<Entry> registry) {
        return ((IRegistryDataMapExtension<Entry>) registry).getDataMaps();
    }

    private static DynamicRegistry<?> registry(String name) throws ReflectiveOperationException {
        var sync = Class.forName("dev.shadowsoffire.placebo.reload.DynamicRegistry$SyncManagement");
        Map<String, DynamicRegistry<?>> registries = field(sync, "SYNC_REGISTRY");
        return registries.get(name);
    }

    private static void writeRegistry(FriendlyByteBuf buffer, DynamicRegistry<?> registry) throws ReflectiveOperationException {
        Codec<Object> codec = get(DynamicRegistry.class, registry, "codecs");
        buffer.writeCollection(registry.getKeys().stream().sorted().toList(), (output, key) -> {
            output.writeResourceLocation(key);
            output.writeNbt((CompoundTag) codec.encodeStart(NbtOps.INSTANCE, registry.getValue(key)).getOrThrow(false, message -> {}));
        });
    }

    private static void readRegistry(FriendlyByteBuf buffer, DynamicRegistry<?> registry) throws ReflectiveOperationException {
        Codec<Object> codec = get(DynamicRegistry.class, registry, "codecs");
        Map<ResourceLocation, Object> staged = get(DynamicRegistry.class, registry, "staged");
        staged.clear();
        staged.putAll(buffer.readMap(FriendlyByteBuf::readResourceLocation,
                input -> codec.parse(NbtOps.INSTANCE, input.readNbt()).getOrThrow(false, message -> {})));
        var publish = DynamicRegistry.class.getDeclaredMethod("pushStagedToLive");
        publish.setAccessible(true);
        publish.invoke(registry);
        staged.clear();
    }

    private static CodecDataManager<?> spells() throws ReflectiveOperationException {
        Map<ResourceLocation, CodecDataManager<?>> managers = field(CodecDataManager.class, "DATA_MANAGER");
        return managers.get(ResourceLocation.fromNamespaceAndPath("arsmagicalegacy", "spell_parts"));
    }

    private static <Value> void writeSpells(FriendlyByteBuf buffer, CodecDataManager<Value> spells) throws ReflectiveOperationException {
        Codec<Map<ResourceLocation, Value>> codec = get(CodecDataManager.class, spells, "networkCodec");
        var data = new TreeMap<ResourceLocation, Value>();
        spells.keySet().forEach(key -> data.put(key, spells.get(key)));
        buffer.writeUtf(codec.encodeStart(JsonOps.INSTANCE, data).getOrThrow(false, message -> {}).toString(), 4_000_000);
    }

    private static <Value> void readSpells(FriendlyByteBuf buffer, CodecDataManager<Value> spells) throws ReflectiveOperationException {
        Codec<Map<ResourceLocation, Value>> codec = get(CodecDataManager.class, spells, "networkCodec");
        var receive = CodecDataManager.class.getDeclaredMethod("receiveSyncedData", Map.class);
        receive.setAccessible(true);
        receive.invoke(spells, codec.parse(JsonOps.INSTANCE, JsonParser.parseString(buffer.readUtf(4_000_000))).getOrThrow(false, message -> {}));
    }

    private static <Value> Value field(Object owner, String name) throws ReflectiveOperationException {
        return owner instanceof Class<?> type ? get(type, null, name) : get(owner.getClass(), owner, name);
    }

    @SuppressWarnings("unchecked")
    private static <Value> Value get(Class<?> type, Object owner, String name) throws ReflectiveOperationException {
        var field = type.getDeclaredField(name);
        field.setAccessible(true);
        return (Value) field.get(owner);
    }
}
