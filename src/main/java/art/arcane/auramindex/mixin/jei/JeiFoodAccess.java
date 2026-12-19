package art.arcane.auramindex.mixin.jei;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Item.class)
public interface JeiFoodAccess {
    @Mutable
    @Accessor("foodProperties")
    void auram$food(FoodProperties food);
}
