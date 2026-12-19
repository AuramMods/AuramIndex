package art.arcane.auramindex.join;

import art.arcane.auramindex.AuramIndex;
import art.arcane.auramindex.client.jei.StaticCreativeCategories;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = AuramIndex.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class JoinSnapshotClientSetup {
    private JoinSnapshotClientSetup() {}

    @SubscribeEvent
    public static void reloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> StaticCreativeCategories.resourcesChanged());
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(JoinSnapshots::loadClientSnapshot);
        if (ModList.get().isLoaded("jei") && System.getProperty("auram.jei.export") != null) {
            MinecraftForge.EVENT_BUS.addListener(JeiCatalogData::export);
        }
        if (ModList.get().isLoaded("ftbquests")) {
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent tick) -> {
                if (tick.phase == TickEvent.Phase.END) QuestDefinitionClient.prepareAtTitle();
            });
        }
    }
}
