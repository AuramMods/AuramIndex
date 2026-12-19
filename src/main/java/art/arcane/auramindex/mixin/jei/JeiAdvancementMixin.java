package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "de.melanx.jea.client.ClientAdvancements", remap = false)
abstract class JeiAdvancementMixin {
    @Inject(method = "update", at = @At(value = "INVOKE",
            target = "Lde/melanx/jea/JustEnoughAdvancementsJEIPlugin;runtimeOptional(Ljava/util/function/Consumer;)V"), cancellable = true)
    private static void auram$keepAdvancementCatalog(CallbackInfo callback) {
        if (JeiPreload.ready()) callback.cancel();
    }
}
