package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiSessions;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.gui.bookmarks.IBookmark;
import mezz.jei.gui.config.ILookupHistoryConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Supplier;

@Pseudo
@Mixin(targets = "mezz.jei.gui.overlay.bookmarks.history.LookupHistory", remap = false)
abstract class JeiHistorySessionMixin {
    @Shadow @Final private List<IBookmark> elements;
    @Shadow private void notifyListeners() { throw new AssertionError(); }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void auram$history(IRecipeManager recipes, IIngredientManager ingredients, IFocusFactory focuses,
                               Supplier<Integer> limit, ILookupHistoryConfig config, CallbackInfo callback) {
        JeiSessions.onChange(active -> {
            elements.clear();
            if (active) elements.addAll(config.load(recipes, ingredients, focuses));
            notifyListeners();
        });
    }

    @ModifyArg(method = "add", at = @At(value = "INVOKE", target = "Lmezz/jei/gui/config/ILookupHistoryConfig;save(Lmezz/jei/api/recipe/IRecipeManager;Lmezz/jei/api/runtime/IIngredientManager;Lmezz/jei/api/recipe/IFocusFactory;Ljava/util/List;)V"), index = 3)
    private List<IBookmark> auram$snapshotDelayedSave(List<IBookmark> history) {
        return List.copyOf(history);
    }
}
