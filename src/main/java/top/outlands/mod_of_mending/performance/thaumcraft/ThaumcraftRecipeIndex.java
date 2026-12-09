package top.outlands.mod_of_mending.performance.thaumcraft;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import top.outlands.mod_of_mending.common.ModOfMending;

/**
 * The crafting recipes of the game, by the item they make.
 *
 * <p>Thaumcraft works out the aspects of an item by walking every crafting recipe in the game and asking each one for
 * its result, for every item it has no aspects for. Asking a recipe for its result is not free - a mod's recipe may
 * build its output from scratch, and Ender IO's builds three stacks a call - so that walk costs far more than the
 * aspect lookup it is doing. This answers "which recipes make this item" from one pass over the registry, in which
 * every recipe is asked once.
 *
 * <p>Rebuilt whenever the number of registered recipes changes, which is how a recipe is added or removed.
 */
public final class ThaumcraftRecipeIndex {

    private static volatile Map<Integer, List<IRecipe>> index;
    private static volatile int builtAtSize = -1;

    private ThaumcraftRecipeIndex() {
    }

    /**
     * @return the recipes whose result is this item, in the order the registry lists them; empty for an item no
     * recipe makes, and for one that is not a registered item
     */
    public static List<IRecipe> forItem(Item item) {
        int id = Item.getIdFromItem(item);
        if (id <= 0) {
            return Collections.emptyList();
        }

        Set<ResourceLocation> keys = CraftingManager.REGISTRY.getKeys();
        int size = keys.size();
        Map<Integer, List<IRecipe>> current = index;

        if (current == null || size != builtAtSize) {
            synchronized (ThaumcraftRecipeIndex.class) {
                if (index == null || size != builtAtSize) {
                    build(keys);
                }
                current = index;
            }
        }

        List<IRecipe> recipes = current.get(id);
        return recipes != null ? recipes : Collections.emptyList();
    }

    private static void build(Set<ResourceLocation> keys) {
        long started = System.nanoTime();
        Map<Integer, List<IRecipe>> built = new HashMap<>(4096);

        for (ResourceLocation key : keys) {
            IRecipe recipe = CraftingManager.REGISTRY.getObject(key);
            if (recipe == null) {
                continue;
            }

            ItemStack output = recipe.getRecipeOutput();
            if (output == null || output.getItem() == null) {
                continue;
            }

            // The same rule the walk applies: a recipe whose result is not a registered item is not a candidate.
            int id = Item.getIdFromItem(output.getItem());
            if (id <= 0) {
                continue;
            }

            built.computeIfAbsent(id, k -> new ArrayList<>(2)).add(recipe);
        }

        index = built;
        builtAtSize = keys.size();
        ModOfMending.LOGGER.info("Indexed {} crafting recipes by the item they make, {} items, in {} ms",
            keys.size(), built.size(), (System.nanoTime() - started) / 1_000_000L);
    }
}
