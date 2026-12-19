package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import com.wdiscute.starcatcher.Starcatcher;
import com.wdiscute.starcatcher.compat.jei.StarcatcherJeiFPRecipe;
import com.wdiscute.starcatcher.fish.FishProperties;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.wdiscute.starcatcher.compat.jei.StarcatcherJeiFPRecipe", remap = false)
abstract class JeiFishMixin {
    @Unique private Registry<FishProperties> auram$fish;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void auram$catalogFish(CallbackInfo callback) {
        var connection = JeiPreload.connection();
        if (connection != null) auram$fish = connection.registryAccess().registryOrThrow(Starcatcher.FISH_REGISTRY_KEY);
    }

    @Inject(method = "getRegistryName(Lcom/wdiscute/starcatcher/compat/jei/StarcatcherJeiFPRecipe$Recipe;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void auram$catalogName(StarcatcherJeiFPRecipe.Recipe recipe, CallbackInfoReturnable<ResourceLocation> callback) {
        if (auram$fish != null) callback.setReturnValue(auram$fish.getKey(recipe.fp()));
    }
}
