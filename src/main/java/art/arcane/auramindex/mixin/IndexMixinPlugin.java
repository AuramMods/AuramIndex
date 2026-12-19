package art.arcane.auramindex.mixin;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

import java.io.IOException;
import java.util.List;
import java.util.Set;

public final class IndexMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String optionalTarget = switch (mixinClassName) {
            case "art.arcane.auramindex.mixin.jei.JeiTradeAccess" -> "jeresources.collection.TradeList$Trade";
            case "art.arcane.auramindex.mixin.jei.ModernFixSearchRevisionMixin" ->
                    "org.embeddedt.modernfix.searchtree.JEIBackedSearchTree";
            case "art.arcane.auramindex.mixin.ftbquests.ServerQuestDefinitionsMixin" ->
                    "dev.ftb.mods.ftbquests.quest.ServerQuestFile";
            case "art.arcane.auramindex.mixin.ftbquests.PackedQuestDefinitionsMixin" ->
                    "dev.ftb.mods.ftbquests.quest.BaseQuestFile";
            case "art.arcane.auramindex.mixin.cyclic.JeiCraftingRegistrationMixin",
                    "art.arcane.auramindex.mixin.industrialforegoing.StoneWorkCraftingLookupMixin",
                    "art.arcane.auramindex.mixin.industrialforegoing.StoneWorkRecipeRegistrationMixin",
                    "art.arcane.auramindex.mixin.jerm.JeiRepairIngredientsMixin",
                    "art.arcane.auramindex.mixin.mekanism.JeiReplicatorRecipeMixin",
                    "art.arcane.auramindex.mixin.psychedelicraft.JeiFluidFocusMixin" ->
                    "mezz.jei.api.gui.builder.IRecipeLayoutBuilder";
            default -> mixinClassName.startsWith("art.arcane.auramindex.mixin.jei.")
                    ? "mezz.jei.api.runtime.IJeiRuntime" : null;
        };
        if (optionalTarget == null) return true;
        try {
            ClassNode dependency = MixinService.getService().getBytecodeProvider().getClassNode(optionalTarget);
            if (mixinClassName.equals("art.arcane.auramindex.mixin.psychedelicraft.JeiFluidFocusMixin")) {
                return dependency.methods.stream().noneMatch(method ->
                        method.name.equals("createFocusLink") && method.desc.equals("(Ljava/util/Collection;)V"));
            }
            return true;
        } catch (ClassNotFoundException missing) {
            return false;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read " + optionalTarget, failure);
        }
    }

    @Override public void onLoad(String mixinPackage) { }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) { }
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) { }
}
