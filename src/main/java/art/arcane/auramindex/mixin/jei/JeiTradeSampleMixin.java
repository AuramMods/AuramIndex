package art.arcane.auramindex.mixin.jei;

import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "jeresources.collection.TradeList", remap = false)
abstract class JeiTradeSampleMixin {
    @Redirect(method = "addITradeList", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;create()Lnet/minecraft/util/RandomSource;", remap = true))
    private RandomSource auram$sampleOffers() {
        return System.getProperty("auram.jei.export") == null ? RandomSource.create() : RandomSource.create(104729L);
    }
}
