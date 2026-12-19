package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiSessions;
import art.arcane.auramindex.client.jei.JeiRecipePages;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.common.Internal;
import mezz.jei.common.config.RecipeSorterStage;
import mezz.jei.gui.recipes.IRecipeLayoutWithButtonsFactory;
import mezz.jei.gui.recipes.layouts.IRecipeLayoutList;
import mezz.jei.gui.recipes.layouts.RecipeLayoutDrawableErrored;
import mezz.jei.gui.recipes.lookups.IFocusedRecipes;
import mezz.jei.gui.recipes.lookups.ILookupState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;

@Pseudo
@Mixin(targets = "mezz.jei.gui.recipes.RecipeGuiLogic", remap = false)
abstract class JeiRecipeSelectionMixin {
    @Shadow @Final private IRecipeManager recipeManager;
    @Shadow @Final private IRecipeLayoutWithButtonsFactory recipeLayoutFactory;
    @Shadow private boolean initialState;
    @Shadow private ILookupState state;
    @Shadow private IRecipeCategory<?> cachedRecipeCategory;
    @Shadow private IRecipeLayoutList cachedRecipeLayoutsWithButtons;

    @Inject(method = "createRecipeLayoutsWithButtons", at = @At("HEAD"), cancellable = true)
    private <Recipe> void auram$visibleLayouts(Set<RecipeSorterStage> stages, IFocusedRecipes<Recipe> results,
                                              AbstractContainerMenu menu, Player player, CallbackInfoReturnable<IRecipeLayoutList> callback) {
        if (stages.contains(RecipeSorterStage.CRAFTABLE)) return;
        var category = results.getRecipeCategory();
        var focuses = state.getFocuses();
        var background = Internal.getTextures().getRecipeBackground();
        callback.setReturnValue(new JeiRecipePages<>(category, results.getRecipes(), stages.contains(RecipeSorterStage.BOOKMARKED), recipe -> {
            var layout = recipeManager.createRecipeLayoutDrawable(category, recipe, focuses, background, 4).orElseGet(() -> {
                recipeManager.hideRecipes(category.getRecipeType(), List.of(recipe));
                return new RecipeLayoutDrawableErrored<>(category, recipe, background, 4);
            });
            return recipeLayoutFactory.create(layout);
        }));
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void auram$releaseTransferLayouts(CallbackInfo callback) {
        var emptySelection = state;
        JeiSessions.onChange(active -> {
            if (!active) {
                state = emptySelection;
                initialState = true;
                cachedRecipeCategory = null;
                cachedRecipeLayoutsWithButtons = null;
            }
        });
    }
}
