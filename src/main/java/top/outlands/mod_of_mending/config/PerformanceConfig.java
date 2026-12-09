package top.outlands.mod_of_mending.config;

import net.minecraftforge.common.config.Config;

/**
 * Patches that make a mod start faster.
 */
public class PerformanceConfig {

    @Config.Name("Index Thaumcraft's crafting recipes")
    @Config.Comment({
            "Thaumcraft works out the aspects of an item by walking every crafting recipe in the game and asking each",
            "one for its result, for every item it has no aspects for. Asking a recipe for its result is not free - a",
            "mod's recipe may build its output from scratch - so this indexes the recipes by the item they make, once,",
            "and looks up only the ones that make the item. The aspects an item gets are the same.",
            "Only for Thaumcraft 1.12.2-6.1.BETA26."
    })
    public boolean indexThaumcraftRecipes = true;
}
