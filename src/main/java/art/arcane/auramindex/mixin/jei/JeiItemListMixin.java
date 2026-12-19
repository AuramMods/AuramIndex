package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.join.JeiDisplayData;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.library.plugins.vanilla.ingredients.ItemStackListFactory", remap = false)
abstract class JeiItemListMixin {
    @Inject(method = "create", at = @At("HEAD"), cancellable = true)
    private static void auram$loadItems(CallbackInfoReturnable<List<ItemStack>> callback) {
        if (JeiDisplayData.items() != null) callback.setReturnValue(JeiDisplayData.items());
    }

    @Inject(method = "create", at = @At("RETURN"))
    private static void auram$exportItems(CallbackInfoReturnable<List<ItemStack>> callback) {
        if (System.getProperty("auram.jei.export") != null) JeiDisplayData.capture(callback.getReturnValue());
    }
}
