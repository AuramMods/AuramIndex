package art.arcane.auramindex;

import art.arcane.auramindex.join.JoinSnapshotNetwork;
import art.arcane.auramindex.join.QuestDefinitionNetwork;
import art.arcane.auramindex.join.RecipeReloadNetwork;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod(AuramIndex.MOD_ID)
public final class AuramIndex {
    public static final String MOD_ID = "auramindex";

    public AuramIndex() {
        JoinSnapshotNetwork.register();
        if (ModList.get().isLoaded("ftbquests")) QuestDefinitionNetwork.register();
        RecipeReloadNetwork.register();
    }
}
