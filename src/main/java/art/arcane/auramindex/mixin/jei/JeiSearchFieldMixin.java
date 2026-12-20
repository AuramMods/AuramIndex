package art.arcane.auramindex.mixin.jei;

import mezz.jei.gui.input.GuiTextFieldFilter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(value = GuiTextFieldFilter.class, remap = false)
abstract class JeiSearchFieldMixin extends EditBox {
    private JeiSearchFieldMixin(Font font, int left, int top, int width, int height, Component label) {
        super(font, left, top, width, height, label);
    }

    @Override
    protected boolean clicked(double mouseX, double mouseY) {
        return isMouseOver(mouseX, mouseY);
    }
}
