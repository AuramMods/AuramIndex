package art.arcane.auramindex.mixin.jei;

import com.google.common.collect.Multimap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "net.darkhax.itemstages.RestrictionManager", remap = false)
public interface JeiRestrictionAccess {
    @Accessor("restrictions") Multimap<?, ?> auram$restrictions();
}
