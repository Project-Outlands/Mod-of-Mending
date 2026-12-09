package top.outlands.mod_of_mending.performance.mixin.thaumcraft;

import java.util.ArrayList;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.NonNullList;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;
import thaumcraft.api.crafting.IArcaneRecipe;
import thaumcraft.common.lib.crafting.ThaumcraftCraftingManager;
import top.outlands.mod_of_mending.common.ModOfMending;
import top.outlands.mod_of_mending.performance.thaumcraft.ThaumcraftRecipeIndex;

/**
 * Thaumcraft's aspect generation from crafting recipes, over the recipes that make the item instead of over all of
 * them.
 */
@Mixin(value = ThaumcraftCraftingManager.class, remap = false)
public class ThaumcraftCraftingManagerMixin {

    @Shadow
    private static AspectList getAspectsFromIngredients(NonNullList<Ingredient> ingredients, ItemStack recipeOut, IRecipe recipe, ArrayList<String> history) {
        throw new AssertionError();
    }

    /**
     * The method it replaces, with the walk over the recipe registry turned into a lookup in
     * {@link ThaumcraftRecipeIndex}. The recipes considered are the same ones in the same order, and the aspects
     * picked are the same; what is gone is asking every recipe in the game for its result, once per item.
     */
    @Overwrite
    private static AspectList generateTagsFromCraftingRecipes(ItemStack stack, ArrayList<String> history) {
        List<IRecipe> candidates = ThaumcraftRecipeIndex.forItem(stack.getItem());
        if (candidates.isEmpty()) {
            return null;
        }

        int idS = stack.getMetadata() == 32767 ? 0 : stack.getMetadata();
        AspectList ret = null;
        int value = Integer.MAX_VALUE;

        for (IRecipe recipe : candidates) {
            ItemStack out = recipe.getRecipeOutput();
            if (out == null) {
                continue;
            }

            int idR = out.getMetadata() == 32767 ? 0 : out.getMetadata();
            if (idR != idS) {
                continue;
            }

            try {
                AspectList ph = getAspectsFromIngredients(recipe.getIngredients(), out, recipe, history);
                if (recipe instanceof IArcaneRecipe arcane && arcane.getVis() > 0) {
                    ph.add(Aspect.MAGIC, (int) (Math.sqrt(1 + (double) arcane.getVis() / 2) / out.getCount()));
                }

                for (Aspect as : ph.copy().getAspects()) {
                    if (ph.getAmount(as) <= 0) {
                        ph.remove(as);
                    }
                }

                if (ph.visSize() < value && ph.visSize() > 0) {
                    ret = ph;
                    value = ph.visSize();
                }
            } catch (Exception e) {
                ModOfMending.LOGGER.error(e);
            }
        }

        return ret;
    }
}
