package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.join.JeiDisplayData;
import jeresources.registry.VillagerRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "jeresources.util.VillagersHelper", remap = false)
abstract class JeiVillagerMixin {
    @Inject(method = "initRegistry", at = @At("HEAD"), cancellable = true)
    private static void auram$trades(VillagerRegistry registry, CallbackInfo callback) {
        if (JeiDisplayData.trades() != null) {
            registry.getVillagers().addAll(JeiDisplayData.trades());
            callback.cancel();
        }
    }
}
