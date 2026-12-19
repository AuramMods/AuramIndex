package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiSessions;
import art.arcane.auramindex.client.jei.JeiRecipePages;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.config.IClientConfig;
import mezz.jei.gui.bookmarks.BookmarkList;
import mezz.jei.gui.bookmarks.IBookmark;
import mezz.jei.gui.config.IBookmarkConfig;
import net.minecraft.core.RegistryAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Set;

@Pseudo
@Mixin(targets = "mezz.jei.gui.bookmarks.BookmarkList", remap = false)
abstract class JeiBookmarkSessionMixin {
    @Shadow @Final private List<IBookmark> bookmarksList;
    @Shadow @Final private Set<IBookmark> bookmarksSet;
    @Shadow public abstract void notifyListenersOfChange();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void auram$bookmarks(IRecipeManager recipes, IFocusFactory focuses, IIngredientManager ingredients,
                                 RegistryAccess registries, IBookmarkConfig config, IClientConfig settings,
                                 IGuiHelper gui, CallbackInfo callback) {
        JeiRecipePages.bookmarks(bookmarksList);
        JeiSessions.onChange(active -> {
            bookmarksList.clear();
            bookmarksSet.clear();
            if (active) config.loadBookmarks(recipes, focuses, gui, ingredients, registries, (BookmarkList) (Object) this);
            notifyListenersOfChange();
        });
    }
}
