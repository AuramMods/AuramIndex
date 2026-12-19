package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Entity.class)
abstract class JeiPlayerMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/entity/Entity;gatherCapabilities()V"))
    private void auram$realCapabilities(Entity entity, Operation<Void> original) {
        if (!(entity instanceof LocalPlayer) || JeiPreload.connection() == null) original.call(entity);
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/eventbus/api/IEventBus;post(Lnet/minecraftforge/eventbus/api/Event;)Z"))
    private boolean auram$realPlayerOnly(IEventBus bus, Event event, Operation<Boolean> original) {
        if ((Object) this instanceof LocalPlayer && JeiPreload.connection() != null) return false;
        return original.call(bus, event);
    }
}
