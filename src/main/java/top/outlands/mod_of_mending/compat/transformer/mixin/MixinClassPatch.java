package top.outlands.mod_of_mending.compat.transformer.mixin;

/**
 * One edit to a mixin class, applied by {@link MixinClassTransformer} before Mixin reads the class.
 *
 * <p>Mixin loads a mixin class while its configuration is parsed and keeps the class tree it built then for the rest
 * of the game, so everything Mixin takes from the annotations - an injection target, an {@code @At} selector - is
 * fixed at that point. A patch therefore has to run while those bytes are being read, which only the regular
 * transformer chain does; an {@code IExplicitTransformer} runs when the class is defined, which is too late.</p>
 */
public interface MixinClassPatch {

    /**
     * @return the mixin class this patch is for, spelled the way {@code transformedName} spells it
     */
    String mixinClass();

    /**
     * @param mixinClass the bytes Mixin is about to read
     * @return the patched bytes, or {@code mixinClass} itself when there is nothing to change
     */
    byte[] apply(byte[] mixinClass);
}
