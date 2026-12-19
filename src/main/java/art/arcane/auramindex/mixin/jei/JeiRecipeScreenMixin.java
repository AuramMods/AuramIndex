package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiSessions;
import mezz.jei.gui.recipes.IRecipeGuiLogic;
import mezz.jei.gui.recipes.RecipeGuiLayouts;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.gui.recipes.RecipesGui", remap = false)
abstract class JeiRecipeScreenMixin {
    @Shadow private Screen parentScreen;
    @Shadow @Final private IRecipeGuiLogic logic;
    @Shadow @Final private RecipeGuiLayouts layouts;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void auram$releaseContainer(CallbackInfo callback) {
        JeiSessions.onChange(active -> {
            if (!active) {
                parentScreen = null;
                logic.clearHistory();
                layouts.setRecipeLayoutsWithButtons(List.of());
            }
        });
    }
}
