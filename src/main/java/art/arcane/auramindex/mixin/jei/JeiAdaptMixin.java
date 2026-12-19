package art.arcane.auramindex.mixin.jei;

import art.arcane.adapt.client.items.ItemIndex;
import art.arcane.auramindex.client.jei.JeiPreload;
import art.arcane.auramindex.join.JeiDisplayData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Pseudo
@Mixin(targets = "art.arcane.adapt.client.items.jei.AdaptJeiPlugin", remap = false)
abstract class JeiAdaptMixin {
    @Redirect(method = "registerItemSubtypes", at = @At(value = "INVOKE", target = "Lart/arcane/adapt/client/items/ItemIndex;knownBases()Ljava/util/Set;"))
    private Set<Item> auram$subtypes(ItemIndex index) {
        if (!JeiPreload.registering()) return index.knownBases();
        var bases = new LinkedHashSet<>(((JeiAdaptAccess) (Object) index).auram$defaultBases());
        JeiDisplayData.adaptItems().forEach(stack -> bases.add(stack.getItem()));
        return bases;
    }

    @Redirect(method = "onRuntimeAvailable", at = @At(value = "INVOKE", target = "Lart/arcane/adapt/client/items/ItemIndex;listen(Ljava/lang/Runnable;)V"))
    private void auram$staticCatalog(ItemIndex index, Runnable refresh) {
        if (!JeiPreload.registering()) index.listen(refresh);
    }

    @Redirect(method = "refresh", at = @At(value = "INVOKE", target = "Lart/arcane/adapt/client/items/ItemIndex;stacks()Ljava/util/List;"))
    private static List<ItemStack> auram$items(ItemIndex index) {
        return JeiPreload.registering() ? JeiDisplayData.adaptItems() : index.stacks();
    }
}
