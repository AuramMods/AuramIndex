package art.arcane.auramindex.mixin.jei;

import com.google.common.collect.ImmutableTable;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Pseudo
@Mixin(targets = "mezz.jei.library.recipes.RecipeTransferManager", remap = false)
abstract class JeiCuriosTransferMixin {
    @Shadow @Final private ImmutableTable<Class<? extends AbstractContainerMenu>, RecipeType<?>, IRecipeTransferHandler<?, ?>> recipeTransferHandlers;

    @ModifyReturnValue(method = "getRecipeTransferHandler", at = @At("RETURN"))
    private Optional<IRecipeTransferHandler<?, ?>> auram$curiosCraftingGrid(Optional<IRecipeTransferHandler<?, ?>> handler,
                                                                          AbstractContainerMenu menu, IRecipeCategory<?> category) {
        if (handler.isPresent() || !(menu instanceof InventoryMenu)
                || !menu.getClass().getName().equals("top.theillusivec4.curios.common.inventory.container.CuriosContainerV2")
                || !RecipeTypes.CRAFTING.equals(category.getRecipeType())) return handler;
        return Optional.ofNullable(recipeTransferHandlers.get(InventoryMenu.class, RecipeTypes.CRAFTING));
    }
}
