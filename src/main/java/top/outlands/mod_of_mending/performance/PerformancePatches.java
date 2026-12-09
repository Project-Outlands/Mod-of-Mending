package top.outlands.mod_of_mending.performance;

/**
 * Registration of the performance patches that are not mixins: transformers, and mixin configs that have to be
 * loaded late. A performance mixin needs nothing here - it applies itself when the class it patches loads.
 *
 * <p>Called from the loading plugin, next to the compatibility transformers.
 */
public final class PerformancePatches {

    private PerformancePatches() {
    }

    public static void register() {
        // Every patch so far is a mixin.
    }
}
