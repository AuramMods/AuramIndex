package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.creative.CreativeSidebar;
import art.arcane.auramindex.client.jei.JeiSearchState;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.gui.filter.IFilterTextSource;
import mezz.jei.gui.ingredients.IngredientFilter;
import mezz.jei.gui.overlay.elements.IElement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.gui.ingredients.IngredientFilter", remap = false)
abstract class JeiFilterMixin implements JeiSearchState.Filter {
    @Shadow @Final private IFilterTextSource filterTextSource;
    @Shadow private List<IElement<?>> ingredientListCached;
    @Unique private List<IElement<?>> auram$unfiltered;
    @Unique private List<?> auram$allItems;
    @Unique private long auram$revision;

    @Override public long auram$searchRevision() { return auram$revision; }

    @Inject(method = "invalidateCache", at = @At("HEAD"))
    private void auram$invalidateCreativeSearch(CallbackInfo callback) {
        auram$unfiltered = null;
        auram$allItems = null;
        auram$revision++;
    }

    @Redirect(method = "lambda$new$0", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/ingredients/IngredientFilter;invalidateCache()V"))
    private void auram$changeQuery(IngredientFilter filter) {
        ingredientListCached = filterTextSource.getFilterText().isEmpty() ? auram$unfiltered : null;
        auram$revision++;
    }

    @Inject(method = "getElements", at = @At("RETURN"))
    private void auram$rememberSort(CallbackInfoReturnable<List<IElement<?>>> callback) {
        if (filterTextSource.getFilterText().isEmpty()) auram$unfiltered = callback.getReturnValue();
    }

    @Inject(method = "getFilteredIngredients", at = @At("HEAD"), cancellable = true)
    private void auram$reuseItems(IIngredientType<?> type, CallbackInfoReturnable<List<?>> callback) {
        if (type == VanillaTypes.ITEM_STACK && auram$allItems != null && filterTextSource.getFilterText().isEmpty()) {
            callback.setReturnValue(auram$allItems);
        }
    }

    @Inject(method = "getFilteredIngredients", at = @At("RETURN"))
    private void auram$rememberItems(IIngredientType<?> type, CallbackInfoReturnable<List<?>> callback) {
        if (type == VanillaTypes.ITEM_STACK && filterTextSource.getFilterText().isEmpty()) auram$allItems = callback.getReturnValue();
    }

    @Inject(method = "notifyListenersOfChange", at = @At("TAIL"))
    private void auram$refreshCreativeSidebar(CallbackInfo callback) { CreativeSidebar.jeiChanged(); }

    @Inject(method = "rebuildItemFilter", at = @At("HEAD"), cancellable = true)
    private void auram$keepLaunchIndex(CallbackInfo callback) { callback.cancel(); }
}
