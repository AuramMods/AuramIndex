package art.arcane.auramindex.mixin.jei;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.state.AttachmentData", remap = false)
public interface JeiResearchAccess {
    @Invoker("attachEntity")
    static void auram$attachEmptyResearch(AttachCapabilitiesEvent<Entity> event) { throw new AssertionError(); }
}
