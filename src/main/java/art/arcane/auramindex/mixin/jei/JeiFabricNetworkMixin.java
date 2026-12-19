package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.networking.client.ClientNetworkingImpl", remap = false)
abstract class JeiFabricNetworkMixin {
    @Inject(method = "setClientPlayAddon", at = @At("HEAD"), cancellable = true)
    private static void auram$realPlayOnly(CallbackInfo callback) {
        if (JeiPreload.registering()) callback.cancel();
    }
}
