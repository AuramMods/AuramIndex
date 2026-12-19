package art.arcane.auramindex.mixin.jei;

import art.arcane.auramindex.client.jei.JeiPreload;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
abstract class JeiLaunchMixin {
    @Inject(method = "setInitialScreen", at = @At("HEAD"), cancellable = true)
    private void auram$finishCatalog(CallbackInfo callback) {
        Minecraft client = (Minecraft) (Object) this;
        try {
            JeiPreload.start(client);
        } catch (IllegalStateException failure) {
            LogUtils.getLogger().error("Auram JEI startup failed", failure);
            client.setScreen(new AlertScreen(client::stop, Component.literal("Auram JEI startup failed"),
                    Component.literal(failure.getMessage()), Component.translatable("menu.quit"), false));
            callback.cancel();
        }
    }

    @Inject(method = "getConnection", at = @At("HEAD"), cancellable = true)
    private void auram$catalogRecipes(CallbackInfoReturnable<ClientPacketListener> callback) {
        ClientPacketListener snapshot = JeiPreload.connection();
        if (snapshot != null) callback.setReturnValue(snapshot);
    }
}
