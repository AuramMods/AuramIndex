package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mezz.jei.forge.startup.StartEventObserver", remap = false)
abstract class JeiLifecycleMixin {
    @Shadow @Final private Runnable startRunnable;

    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private void auram$registerAtStartup(CallbackInfo callback) {
        JeiPreload.register(startRunnable);
        callback.cancel();
    }
}
