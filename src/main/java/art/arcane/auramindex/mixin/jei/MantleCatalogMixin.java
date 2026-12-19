package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.join.JeiCatalogData;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "slimeknights.mantle.data.loadable.common.RegistryLoadable", remap = false)
abstract class MantleCatalogMixin<Value> {
    @Shadow @Final private Registry<Value> registry;

    @Inject(method = "decode", at = @At("HEAD"), cancellable = true)
    private void auram$namedEntry(FriendlyByteBuf buffer, @Coerce Object context, CallbackInfoReturnable<Value> callback) {
        if (buffer instanceof JeiCatalogData.CatalogBuffer) callback.setReturnValue(buffer.readById(registry));
    }
}
