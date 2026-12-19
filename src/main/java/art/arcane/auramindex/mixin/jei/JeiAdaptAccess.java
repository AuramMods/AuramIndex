package art.arcane.auramindex.mixin.jei;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;

@Pseudo
@Mixin(targets = "art.arcane.adapt.client.items.ItemIndex", remap = false)
public interface JeiAdaptAccess {
    @Invoker("defaultBases") Set<Item> auram$defaultBases();
}
