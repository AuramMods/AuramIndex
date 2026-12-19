package art.arcane.auramindex.client.jei;

import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.gui.bookmarks.IBookmark;
import mezz.jei.gui.bookmarks.RecipeBookmark;
import mezz.jei.gui.recipes.RecipeLayoutWithButtons;
import mezz.jei.gui.recipes.layouts.IRecipeLayoutList;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public final class JeiRecipePages<Recipe> implements IRecipeLayoutList {
    private static List<IBookmark> bookmarks = List.of();
    private final List<Recipe> recipes;
    private final Function<Recipe, RecipeLayoutWithButtons<?>> draw;
    private final Map<Integer, RecipeLayoutWithButtons<?>> layouts = new HashMap<>();

    public static void bookmarks(List<IBookmark> entries) {
        bookmarks = entries;
    }

    public JeiRecipePages(IRecipeCategory<Recipe> category, List<Recipe> results, boolean bookmarksFirst,
                          Function<Recipe, RecipeLayoutWithButtons<?>> draw) {
        this.draw = draw;
        this.recipes = bookmarksFirst ? order(category, results) : results;
    }

    private static <Recipe> List<Recipe> order(IRecipeCategory<Recipe> category, List<Recipe> recipes) {
        var ids = new HashSet<ResourceLocation>();
        for (var bookmark : bookmarks) {
            if (bookmark instanceof RecipeBookmark<?, ?> recipe && recipe.getRecipeCategory() == category) ids.add(recipe.getRecipeUid());
        }
        if (ids.isEmpty()) return recipes;
        var pinned = new ArrayList<Recipe>();
        var others = new ArrayList<Recipe>();
        for (var recipe : recipes) {
            (ids.contains(category.getRegistryName(recipe)) ? pinned : others).add(recipe);
        }
        pinned.addAll(others);
        return pinned;
    }

    @Override public int size() { return recipes.size(); }
    @Override public void tick() { }

    private RecipeLayoutWithButtons<?> layout(int index) {
        return layouts.computeIfAbsent(index, position -> draw.apply(recipes.get(position)));
    }

    @Override public Optional<RecipeLayoutWithButtons<?>> findFirst() {
        return recipes.isEmpty() ? Optional.empty() : Optional.of(layout(0));
    }

    @Override public List<RecipeLayoutWithButtons<?>> subList(int from, int to) {
        var page = new ArrayList<RecipeLayoutWithButtons<?>>(to - from);
        for (int index = from; index < to; index++) page.add(layout(index));
        return page;
    }
}
