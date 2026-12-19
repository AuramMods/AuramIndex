package art.arcane.auramindex.join;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.quest.reward.RewardAutoClaim;
import dev.ftb.mods.ftbxmodcompat.ftbquests.recipemod_common.WrappedQuest;
import dev.ftb.mods.ftbxmodcompat.ftbquests.recipemod_common.WrappedQuestCache;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.loading.FMLPaths;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class JeiQuestRecipes extends WrappedQuestCache {
    private final List<WrappedQuest> recipes = new ArrayList<>();
    private final Map<Item, List<WrappedQuest>> inputs = new IdentityHashMap<>();
    private final Map<Item, List<WrappedQuest>> outputs = new IdentityHashMap<>();

    public JeiQuestRecipes() {
        var previous = QuestDefinitionClient.TypeIds.capture();
        try {
            var directory = FMLPaths.CONFIGDIR.get().resolve("ftbquests/quests");
            var source = new QuestDefinitionWire.PackedFile(directory);
            source.readDataFull(directory);
            var buffer = QuestDefinitionWire.encode(source);
            try {
                var definitions = new ClientQuestFile();
                definitions.readNetDataFull(buffer);
                definitions.forAllQuests(this::add);
            } finally {
                buffer.release();
            }
        } finally {
            previous.install();
        }
        JoinSnapshots.LOGGER.info("Prepared {} JEI quest displays", recipes.size());
    }

    private void add(Quest quest) {
        if (!quest.showInRecipeMod() || quest.getRewards().isEmpty()) return;
        List<Reward> rewards = quest.getRewards().stream().filter(reward -> reward.getAutoClaimType() != RewardAutoClaim.INVISIBLE
                && reward.getIcon().getIngredient() != null).toList();
        if (rewards.isEmpty()) return;
        var recipe = new WrappedQuest(quest, rewards) {
            @Override public void openQuestGui() {
                var live = ClientQuestFile.INSTANCE.getQuest(quest.id);
                if (live != null) ClientQuestFile.openGui(live, true);
            }
        };
        recipes.add(recipe);
        index(inputs, recipe, recipe.input);
        index(outputs, recipe, recipe.output);
    }

    private static void index(Map<Item, List<WrappedQuest>> index, WrappedQuest recipe, List<List<ItemStack>> slots) {
        slots.stream().flatMap(List::stream).map(ItemStack::getItem).distinct()
                .forEach(item -> index.computeIfAbsent(item, ignored -> new ArrayList<>()).add(recipe));
    }

    private static boolean available(WrappedQuest recipe) {
        if (!ClientQuestFile.exists()) return false;
        var file = ClientQuestFile.INSTANCE;
        var quest = file.getQuest(recipe.quest.id);
        return quest != null && file.selfTeamData.canStartTasks(quest);
    }

    @Override public List<WrappedQuest> findQuestsWithInput(ItemStack stack) {
        return inputs.getOrDefault(stack.getItem(), List.of()).stream().filter(recipe -> recipe.hasInput(stack))
                .filter(JeiQuestRecipes::available).toList();
    }

    @Override public List<WrappedQuest> findQuestsWithOutput(ItemStack stack) {
        return outputs.getOrDefault(stack.getItem(), List.of()).stream().filter(recipe -> recipe.hasOutput(stack))
                .filter(JeiQuestRecipes::available).toList();
    }

    @Override public List<WrappedQuest> getCachedItems() {
        return recipes.stream().filter(JeiQuestRecipes::available).toList();
    }
}
