package top.outlands.mod_of_mending.compat.transformer.mixin;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.FMLLog;

import java.util.HashMap;
import java.util.Map;

/**
 * The single entry point for every patch that has to change a mixin class itself. Add a {@link MixinClassPatch} to
 * the list it is registered with and nothing else has to be touched.
 *
 * <p>This is a regular {@code IClassTransformer} and not an {@code IExplicitTransformer} on purpose. Mixin reads a
 * mixin class through {@code FoundationBytecodeProvider}, which replays the regular transformer chain over the raw
 * bytes and keeps the class tree it builds from the result; the explicit transformers only run in
 * {@code ActualClassLoader.findClass}, when the class is defined, and Mixin has parsed the annotations long before
 * that.</p>
 *
 * <p>Every class which is loaded comes through here, so the lookup is one hash probe: the patches are held in a map
 * keyed by class name instead of being compared one by one. {@code String} caches its hash and the class loader hands
 * the same name down the chain, so a class no patch claims costs a single lookup, however many patches there are.</p>
 */
public class MixinClassTransformer implements IClassTransformer {

    private final Map<String, MixinClassPatch> patches = new HashMap<>();

    public MixinClassTransformer(MixinClassPatch... patches) {
        for (MixinClassPatch patch : patches) {
            MixinClassPatch clash = this.patches.put(patch.mixinClass(), patch);
            if (clash != null) {
                // Two patches for one mixin would each be handed the other's output, so which one wins would be the
                // map's business; a patch which half-applies is worse than no patch.
                throw new IllegalArgumentException("Two mixin patches claim " + patch.mixinClass());
            }
        }
    }

    @Override
    public byte[] transform(String name, String transformedName, byte[] basicClass) {
        if (basicClass == null) {
            return null;
        }
        MixinClassPatch patch = this.patches.get(transformedName);
        if (patch == null) {
            return basicClass;
        }
        try {
            return patch.apply(basicClass);
        } catch (Throwable t) {
            // A patch which cannot do its job leaves the mixin as it was, so the mod fails the way it did before
            // with its own message rather than through this transformer.
            FMLLog.log.warn("Mod of Mending: the patch for the mixin {} failed, leaving the class unchanged",
                    transformedName, t);
            return basicClass;
        }
    }
}
