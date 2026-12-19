package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
abstract class JeiLevelMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;gatherCapabilities()V"))
    private void auram$realCapabilities(ClientLevel level, Operation<Void> original) {
        if (JeiPreload.connection() == null) original.call(level);
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Z"))
    private boolean auram$realLevelOnly(IEventBus bus, Event event, Operation<Boolean> original) {
        return JeiPreload.connection() == null && original.call(bus, event);
    }
}
