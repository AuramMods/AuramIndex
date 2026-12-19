package art.arcane.auramindex.util;

import art.arcane.auramindex.client.creative.CreativeSidebar;
import art.arcane.auramindex.mixin.jei.CreativeJeiSearchAccess;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.constants.VanillaTypes;
import java.util.List;
import art.arcane.auramindex.client.IndexClient;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@JeiPlugin
public class AuramJeiPlugin implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return Objects.requireNonNull(ResourceLocation.tryBuild("auram", "jei_plugin"));
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        var filter = runtime.getIngredientFilter();
        CreativeSidebar.bindJei(filter::getFilterText, () -> filter.getFilteredIngredients(VanillaTypes.ITEM_STACK), () -> {
            if (runtime.getIngredientListOverlay() instanceof CreativeJeiSearchAccess overlay)
                overlay.auram$searchField().setFocused(false);
        });
    }

    @Override
    public void onRuntimeUnavailable() {
        CreativeSidebar.bindJei(() -> "", List::of, () -> {});
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        for (var item : IndexClient.components()) {
            registration.registerSubtypeInterpreter(item.get(), (stack, context) -> {
                String key = IndexClient.materialKey();
                return stack.hasTag() && stack.getTag().contains(key) ? stack.getTag().getString(key) : "";
            });
        }
    }
}
