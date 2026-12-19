package art.arcane.auramindex.client.jei;

import art.arcane.auramindex.AuramIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AuramIndex.MOD_ID, value = Dist.CLIENT)
public final class CreativeCategoryContents {
    private static CreativeModeTab current;
    private static boolean inventoryInvalid;

    private CreativeCategoryContents() {}

    public static void inventory(CreativeModeTab tab, Runnable build) {
        if (Minecraft.getInstance() == null || !Minecraft.getInstance().isSameThread()) {
            build.run();
            return;
        }
        var previous = current;
        current = tab;
        try {
            build.run();
        } finally {
            current = previous;
        }
    }

    public static CreativeModeTab.DisplayItemsGenerator generator(CreativeModeTab tab,
            CreativeModeTab.DisplayItemsGenerator original, CreativeModeTab.ItemDisplayParameters params) {
        if (tab != current || !Minecraft.getInstance().isSameThread()) return original;
        return StaticCreativeCategories.generator(tab, original, params);
    }

    @SubscribeEvent
    public static void tags(TagsUpdatedEvent event) {
        if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED) invalidate();
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        invalidate();
    }

    public static void invalidate() {
        inventoryInvalid = true;
    }

    public static boolean consumeInventoryInvalidation() {
        if (!inventoryInvalid || !Minecraft.getInstance().isSameThread()) return false;
        inventoryInvalid = false;
        return true;
    }

}
