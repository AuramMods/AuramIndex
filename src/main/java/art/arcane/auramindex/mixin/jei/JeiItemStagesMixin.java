package art.arcane.auramindex.mixin.jei;

import net.darkhax.itemstages.RestrictionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.darkhax.itemstages.jei.PluginItemStages", remap = false)
abstract class JeiItemStagesMixin {
    @Inject(method = "collectStagedIngredients", at = @At("HEAD"), cancellable = true)
    private void auram$skipEmptyRules(CallbackInfo callback) {
        if (((JeiRestrictionAccess) RestrictionManager.INSTANCE).auram$restrictions().isEmpty()) callback.cancel();
    }
}
