package art.arcane.auramindex.mixin.industrialforegoing;

import art.arcane.auramindex.compat.industrialforegoing.StoneWorkRecipeLookup;
import art.arcane.auramindex.join.JeiDisplayData;
import com.buuz135.industrial.plugin.jei.category.StoneWorkCategory;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "com.buuz135.industrial.plugin.jei.JEICustomPlugin", remap = false)
abstract class StoneWorkRecipeRegistrationMixin {
    @Inject(method = "findAllStoneWorkOutputs", at = @At("HEAD"), cancellable = true)
    private void auram$factoryOutputs(ItemStack input, List<?> modes, CallbackInfoReturnable<List<StoneWorkCategory.Wrapper>> callback) {
        var recipes = JeiDisplayData.stoneWork();
        if (recipes != null) {
            callback.setReturnValue(recipes.stream().filter(recipe -> ItemStack.isSameItemSameTags(input, recipe.getInput())).toList());
        }
    }

    @WrapMethod(method = "registerRecipes")
    private void auram$shareStoneWorkMisses(IRecipeRegistration registration, Operation<Void> original) {
        StoneWorkRecipeLookup.duringRegistration(() -> original.call(registration));
    }
}
