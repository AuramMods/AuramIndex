package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import art.arcane.auramindex.join.JeiQuestRecipes;
import dev.ftb.mods.ftbxmodcompat.ftbquests.recipemod_common.WrappedQuestCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbxmodcompat.ftbquests.jei.QuestRecipeManagerPlugin", remap = false)
abstract class JeiQuestMixin {
    @Redirect(method = "<init>", at = @At(value = "NEW", target = "dev/ftb/mods/ftbxmodcompat/ftbquests/recipemod_common/WrappedQuestCache"))
    private static WrappedQuestCache auram$prepareQuests() {
        return JeiPreload.registering() ? new JeiQuestRecipes() : new WrappedQuestCache();
    }
}
