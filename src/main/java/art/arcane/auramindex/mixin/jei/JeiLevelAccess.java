package art.arcane.auramindex.mixin.jei;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientLevel.class)
public interface JeiLevelAccess {
    @Mutable
    @Accessor("connection")
    void auram$detach(ClientPacketListener listener);
}
