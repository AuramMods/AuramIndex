package art.arcane.auramindex.join;

import art.arcane.adapt.client.items.ItemIndex;
import art.arcane.auramindex.mixin.jei.JeiTradeAccess;
import art.arcane.auramindex.mixin.jei.JeiFoodAccess;
import com.buuz135.industrial.block.resourceproduction.tile.MaterialStoneWorkFactoryTile;
import com.buuz135.industrial.plugin.jei.IndustrialRecipeTypes;
import com.buuz135.industrial.plugin.jei.category.StoneWorkCategory;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import jeresources.entry.AbstractVillagerEntry;
import jeresources.entry.VillagerEntry;
import jeresources.entry.WanderingTraderEntry;
import jeresources.registry.VillagerRegistry;
import mezz.jei.common.Internal;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.ComposterBlock;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class JeiDisplayData {
    private static List<ItemStack> items;
    private static List<ItemStack> adaptItems;
    private static List<AbstractVillagerEntry<?>> trades;
    private static List<StoneWorkCategory.Wrapper> stoneWork;
    private static Object2FloatMap<ItemLike> compost;
    private static Object2FloatMap<ItemLike> original;
    private static final List<JeiFoodAccess> scriptFoods = new ArrayList<>();

    private JeiDisplayData() { }

    public static void capture(List<ItemStack> entries) { items = entries; }
    public static List<ItemStack> items() { return items; }
    public static List<ItemStack> adaptItems() { return adaptItems; }
    public static List<AbstractVillagerEntry<?>> trades() { return trades; }
    public static List<StoneWorkCategory.Wrapper> stoneWork() { return stoneWork; }

    static void write(FriendlyByteBuf buffer) {
        var foods = BuiltInRegistries.ITEM.stream().filter(item -> item.getFoodProperties() != null)
                .sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey)).toList();
        buffer.writeCollection(foods, (output, item) -> {
            var food = item.getFoodProperties();
            output.writeId(BuiltInRegistries.ITEM, item);
            output.writeVarInt(food.getNutrition());
            output.writeFloat(food.getSaturationModifier());
            output.writeBoolean(food.canAlwaysEat());
        });
        buffer.writeCollection(items, JeiDisplayData::stack);
        buffer.writeCollection(ItemIndex.instance().stacks(), JeiDisplayData::stack);
        buffer.writeCollection(VillagerRegistry.getInstance().getVillagers(), JeiDisplayData::villager);
        var actions = List.of(MaterialStoneWorkFactoryTile.ACTION_RECIPES);
        var factory = Internal.getJeiRuntime().getRecipeManager().createRecipeLookup(IndustrialRecipeTypes.STONE_WORK);
        buffer.writeCollection(factory.includeHidden().get().toList(), (output, recipe) -> {
            stack(output, recipe.getInput());
            output.writeCollection(recipe.getModes(), (data, mode) -> data.writeVarInt(actions.indexOf(mode)));
            stack(output, recipe.getOutput());
        });
        var entries = ComposterBlock.COMPOSTABLES.object2FloatEntrySet().stream()
                .sorted(Comparator.comparing(entry -> BuiltInRegistries.ITEM.getKey(entry.getKey().asItem()))).toList();
        buffer.writeCollection(entries, (output, entry) -> {
            output.writeId(BuiltInRegistries.ITEM, entry.getKey().asItem());
            output.writeFloat(entry.getFloatValue());
        });
    }

    static void read(FriendlyByteBuf buffer) {
        int foods = buffer.readVarInt();
        for (int index = 0; index < foods; index++) {
            Item item = buffer.readById(BuiltInRegistries.ITEM);
            var food = new FoodProperties.Builder().nutrition(buffer.readVarInt()).saturationMod(buffer.readFloat());
            if (buffer.readBoolean()) food.alwaysEat();
            if (item.getFoodProperties() == null) {
                var access = (JeiFoodAccess) item;
                scriptFoods.add(access);
                access.auram$food(food.build());
            }
        }
        items = buffer.readList(JeiDisplayData::stack);
        adaptItems = buffer.readList(JeiDisplayData::stack);
        trades = buffer.readList(JeiDisplayData::villager);
        stoneWork = buffer.readList(input -> new StoneWorkCategory.Wrapper(stack(input),
                input.readList(data -> MaterialStoneWorkFactoryTile.ACTION_RECIPES[data.readVarInt()]), stack(input)));
        compost = new Object2FloatOpenHashMap<>();
        int size = buffer.readVarInt();
        for (int index = 0; index < size; index++) compost.put(buffer.readById(BuiltInRegistries.ITEM), buffer.readFloat());
    }

    public static void install() {
        original = new Object2FloatOpenHashMap<>(ComposterBlock.COMPOSTABLES);
        ComposterBlock.COMPOSTABLES.putAll(compost);
    }

    public static void clear() {
        scriptFoods.forEach(item -> item.auram$food(null));
        scriptFoods.clear();
        if (original != null) {
            ComposterBlock.COMPOSTABLES.clear();
            ComposterBlock.COMPOSTABLES.putAll(original);
        }
        original = compost = null;
        trades = null;
        stoneWork = null;
        items = null;
        adaptItems = null;
    }

    private static void stack(FriendlyByteBuf buffer, ItemStack stack) {
        buffer.writeNbt(stack.save(new CompoundTag()));
    }

    private static ItemStack stack(FriendlyByteBuf buffer) { return ItemStack.of(buffer.readNbt()); }

    private static void villager(FriendlyByteBuf buffer, AbstractVillagerEntry<?> villager) {
        buffer.writeBoolean(villager instanceof VillagerEntry);
        if (villager instanceof VillagerEntry entry) buffer.writeId(BuiltInRegistries.VILLAGER_PROFESSION, entry.getProfession());
        buffer.writeVarInt(villager.getMaxLevel());
        for (int level = 0; level < villager.getMaxLevel(); level++) {
            buffer.writeCollection(villager.getVillagerTrades(level), (output, trade) -> {
                stack(output, trade.getMinCostA());
                output.writeVarInt(trade.getMaxCostA().getCount());
                stack(output, trade.getMinCostB());
                output.writeVarInt(trade.getMaxCostB().getCount());
                stack(output, trade.getMinResult());
                output.writeVarInt(trade.getMaxResult().getCount());
            });
        }
    }

    private static AbstractVillagerEntry<?> villager(FriendlyByteBuf buffer) {
        var profession = buffer.readBoolean() ? buffer.readById(BuiltInRegistries.VILLAGER_PROFESSION) : null;
        int levels = buffer.readVarInt();
        var empty = new Int2ObjectOpenHashMap<VillagerTrades.ItemListing[]>();
        for (int level = 1; level <= levels; level++) empty.put(level, new VillagerTrades.ItemListing[0]);
        AbstractVillagerEntry<?> villager = profession == null ? new WanderingTraderEntry(empty) : new VillagerEntry(profession, empty);
        for (int level = 0; level < levels; level++) {
            villager.getVillagerTrades(level).addAll(buffer.readList(input -> {
                var cost = stack(input);
                int maxCost = input.readVarInt();
                var second = stack(input);
                int maxSecond = input.readVarInt();
                var result = stack(input);
                return JeiTradeAccess.auram$newTrade(cost, cost.getCount(), maxCost, second, second.getCount(), maxSecond,
                        result, result.getCount(), input.readVarInt());
            }));
        }
        return villager;
    }
}
