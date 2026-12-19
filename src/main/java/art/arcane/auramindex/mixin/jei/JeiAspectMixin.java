package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.compat.jei.AspectJeiSync", remap = false)
abstract class JeiAspectMixin {
    @Inject(method = {"rebuildAspectStackPages", "refreshIngredients"}, at = @At("HEAD"), cancellable = true)
    private static void auram$keepAspectPages(CallbackInfo callback) {
        if (JeiPreload.ready()) callback.cancel();
    }
}
