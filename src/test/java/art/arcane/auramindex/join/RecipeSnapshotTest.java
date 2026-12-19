package art.arcane.auramindex.join;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertEquals;

public class RecipeSnapshotTest {
    private record Fixture(ResourceLocation id) implements Recipe<Container> {
        @Override public ResourceLocation getId() { return id; }
        @Override public RecipeType<?> getType() { return null; }
        @Override public RecipeSerializer<?> getSerializer() { throw new AssertionError(); }
        @Override public boolean matches(Container container, Level level) { throw new AssertionError(); }
        @Override public boolean canCraftInDimensions(int width, int height) { throw new AssertionError(); }
        @Override public ItemStack assemble(Container container, RegistryAccess access) { throw new AssertionError(); }
        @Override public ItemStack getResultItem(RegistryAccess access) { throw new AssertionError(); }
    }

    private static Recipe<?> recipe(String path) {
        return new Fixture(ResourceLocation.fromNamespaceAndPath("test", path));
    }

    @Test
    public void reconnectBindsNewInstancesWithoutReplacingTheOldIndex() {
        var first = recipe("first");
        var second = recipe("second");
        var previous = (BoundJoinRecipes) SharedRecipeSnapshot.Partition.restore(
                new int[]{0, 0}, null, List.of(first, second), null);
        var earlier = previous.attach(new HashMap<>());
        var replacement = recipe("first");
        var current = (BoundJoinRecipes) SharedRecipeSnapshot.Partition.restore(
                new int[]{0, 0}, null, List.of(second, replacement), null);
        var latest = current.attach(new HashMap<>());
        assertSame(first, earlier.get(first.getId()));
        assertSame(replacement, latest.get(first.getId()));
        assertEquals(List.of(second.getId(), first.getId()), List.copyOf(latest.keySet()));
    }

    @Test
    public void mismatchedGenerationsAndDuplicateIdsCannotBind() {
        assertThrows(IllegalArgumentException.class, () -> SharedRecipeSnapshot.Partition.restore(
                new int[]{-1}, null, List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> SharedRecipeSnapshot.Partition.restore(
                new int[0], null, List.of(recipe("extra")), null));
        assertThrows(IllegalStateException.class, () -> SharedRecipeSnapshot.Partition.restore(
                new int[]{0, 0}, null, List.of(recipe("same"), recipe("same")), null));
    }
}
