package art.arcane.auramindex.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public final class IndexClient {
    private static volatile BiPredicate<Class<?>, CreativeModeTab> tabMatch = (host, tab) -> false;
    private static volatile DoubleSupplier scroll = () -> 0;
    private static volatile Mask clip = GuiGraphics::enableScissor;
    private static volatile List<Supplier<Item>> components = List.of();
    private static volatile String materialKey;

    private IndexClient() {}

    public static void install(BiPredicate<Class<?>, CreativeModeTab> category, DoubleSupplier smoothness,
                               Mask mask, List<Supplier<Item>> items, String key) {
        tabMatch = category;
        scroll = smoothness;
        clip = mask;
        materialKey = key;
        components = List.copyOf(items);
    }

    public static boolean isAuramTab(Class<?> host, CreativeModeTab tab) {
        return tabMatch.test(host, tab);
    }

    public static List<Supplier<Item>> components() {
        return components;
    }

    public static String materialKey() {
        return materialKey;
    }

    public static double smoothness() {
        return scroll.getAsDouble();
    }

    public static void mask(GuiGraphics graphics, int left, int top, int right, int bottom) {
        clip.draw(graphics, left, top, right, bottom);
    }

    @FunctionalInterface
    public interface Mask {
        void draw(GuiGraphics graphics, int left, int top, int right, int bottom);
    }
}
