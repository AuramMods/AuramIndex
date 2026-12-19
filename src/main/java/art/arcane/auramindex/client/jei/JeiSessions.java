package art.arcane.auramindex.client.jei;

import com.mojang.logging.LogUtils;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class JeiSessions {
    private static final List<Consumer<Boolean>> personalState = new ArrayList<>();
    private static boolean connected;

    private JeiSessions() { }

    public static void onChange(Consumer<Boolean> action) {
        personalState.add(action);
    }

    static void listen() {
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> switchSession(true));
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> switchSession(false));
    }

    private static void switchSession(boolean active) {
        if (connected == active) return;
        connected = active;
        long start = System.nanoTime();
        personalState.forEach(action -> action.accept(active));
        LogUtils.getLogger().info("Auram JEI session {} in {} us", active ? "attached" : "detached",
                (System.nanoTime() - start) / 1_000);
    }
}
