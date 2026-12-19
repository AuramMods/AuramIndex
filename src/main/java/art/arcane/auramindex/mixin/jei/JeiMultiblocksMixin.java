package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.Callable;

@Pseudo
@Mixin(targets = "sguest.jeimultiblocks.JeiMultiblocksEventHandler", remap = false)
abstract class JeiMultiblocksMixin {
    @Inject(method = "registerCallback", at = @At("HEAD"), cancellable = true)
    private static void auram$registerImmediately(Callable<Boolean> register, CallbackInfo callback) throws Exception {
        if (JeiPreload.connection() == null) return;
        register.call();
        callback.cancel();
    }
}
