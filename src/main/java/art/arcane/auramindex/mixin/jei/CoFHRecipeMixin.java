package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.join.JeiCatalogData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.crafting.CraftingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "cofh.core.util.crafting.ShapedPotionNBTRecipe$Serializer", remap = false)
abstract class CoFHRecipeMixin {
    @Inject(method = "toNetwork", at = @At(value = "INVOKE", remap = true, shift = At.Shift.AFTER,
            target = "Lnet/minecraft/network/FriendlyByteBuf;writeUtf(Ljava/lang/String;)Lnet/minecraft/network/FriendlyByteBuf;"))
    private void auram$writeMissingCategory(FriendlyByteBuf buffer, @Coerce CraftingRecipe recipe, CallbackInfo callback) {
        if (buffer instanceof JeiCatalogData.CatalogBuffer) buffer.writeEnum(recipe.category());
    }
}
