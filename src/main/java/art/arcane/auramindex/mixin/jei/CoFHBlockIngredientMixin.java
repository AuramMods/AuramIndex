package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.join.JeiCatalogData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Comparator;

@Pseudo
@Mixin(targets = "cofh.lib.common.block.BlockIngredient", remap = false)
abstract class CoFHBlockIngredientMixin {
    @Shadow public abstract Collection<BlockState> getBlockStates();

    @Inject(method = "toNetwork", at = @At("HEAD"), cancellable = true)
    private void auram$writeStates(FriendlyByteBuf buffer, CallbackInfo callback) {
        if (!(buffer instanceof JeiCatalogData.CatalogBuffer)) return;
        var states = getBlockStates().stream().sorted(Comparator.comparing(BlockState::toString)).toList();
        buffer.writeCollection(states, (output, state) -> output.writeNbt(NbtUtils.writeBlockState(state)));
        callback.cancel();
    }

    @Redirect(method = "fromNetwork", at = @At(value = "INVOKE", remap = true, ordinal = 1,
            target = "Lnet/minecraft/network/FriendlyByteBuf;readVarInt()I"))
    private static int auram$readState(FriendlyByteBuf buffer) {
        if (!(buffer instanceof JeiCatalogData.CatalogBuffer)) return buffer.readVarInt();
        return Block.getId(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), buffer.readNbt()));
    }
}
