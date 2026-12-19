package art.arcane.auramindex.mixin.jei;

import jeresources.collection.TradeList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = TradeList.Trade.class, remap = false)
public interface JeiTradeAccess {
    @Invoker("<init>")
    static TradeList.Trade auram$newTrade(ItemStack cost, int minCost, int maxCost, ItemStack second, int minSecond,
                                         int maxSecond, ItemStack result, int minResult, int maxResult) { throw new AssertionError(); }
}
