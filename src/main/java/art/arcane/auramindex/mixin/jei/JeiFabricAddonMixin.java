package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.networking.client.ClientPlayNetworkAddon", remap = false)
abstract class JeiFabricAddonMixin {
    @WrapWithCondition(method = "<init>", at = @At(value = "INVOKE", target =
            "Lnet/fabricmc/fabric/impl/networking/GlobalReceiverRegistry;startSession(Lnet/fabricmc/fabric/impl/networking/AbstractNetworkAddon;)V"))
    private boolean auram$realSessionOnly(@Coerce Object registry, @Coerce Object addon) {
        return !JeiPreload.registering();
    }

    @Inject(method = "lateInit", at = @At("HEAD"), cancellable = true)
    private void auram$realEventsOnly(CallbackInfo callback) {
        if (JeiPreload.registering()) callback.cancel();
    }
}
