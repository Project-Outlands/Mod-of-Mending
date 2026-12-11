package top.outlands.mod_of_mending.compat.transformer.mixin.serverresourceloader;

import net.minecraft.launchwrapper.Launch;
import net.minecraftforge.fml.common.FMLLog;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import top.outlands.mod_of_mending.compat.transformer.mixin.MixinAnnotations;
import top.outlands.mod_of_mending.compat.transformer.mixin.MixinClassPatch;

import java.io.IOException;

/**
 * ServerResourceLoader's {@code CraftingHelperMixin} injects into the per-file lambda of
 * {@code CraftingHelper.loadRecipes(ModContainer)} by the name javac gave it in Forge, {@code lambda$loadRecipes$22}.
 * That number is a counter javac 8 runs across the whole class; javac 25 starts it again for every method, so the
 * same lambda is {@code lambda$loadRecipes$2} in an Outlands jar and Mixin finds no target to inject into.
 *
 * <p>The name is not written down as the one this jar happens to have. The lambda is looked up in the
 * {@code CraftingHelper} which is on the class path by what it captures and what it is handed, so the patch holds
 * whichever counter the compiler used.</p>
 */
public class CraftingHelperMixinPatch implements MixinClassPatch {

    private static final String TARGET = "net.minecraftforge.common.crafting.CraftingHelper";

    /** The name Forge has, and the prefix every other counter gives the same lambda. */
    private static final String FORGE_NAME = "lambda$loadRecipes$22";

    private static final String NAME_PREFIX = "lambda$loadRecipes$";

    /** What the lambda captures (the mod and its context) and what the callback is handed (the root and the file). */
    private static final String PARAMETERS = "(Lnet/minecraftforge/fml/common/ModContainer;"
            + "Lnet/minecraftforge/common/crafting/JsonContext;Ljava/nio/file/Path;Ljava/nio/file/Path;";

    private boolean reported;

    @Override
    public String mixinClass() {
        return "serverresourceloader.mixin.CraftingHelperMixin";
    }

    @Override
    public byte[] apply(byte[] mixinClass) {
        String lambda = lambdaName(craftingHelper());
        if (lambda == null || lambda.equals(FORGE_NAME)) {
            return mixinClass;
        }
        byte[] patched = retarget(mixinClass, lambda);
        if (patched == null) {
            return mixinClass;
        }
        if (!this.reported) {
            // The class goes through here twice, once when Mixin reads it and once when it is defined.
            this.reported = true;
            FMLLog.log.info(
                    "ServerResourceLoader: {} targets {}, which this Forge does not have; retargeted to {}",
                    this.mixinClass(),
                    FORGE_NAME,
                    lambda);
        }
        return patched;
    }

    private static byte[] craftingHelper() {
        try {
            return Launch.classLoader.getClassBytes(TARGET);
        } catch (IOException e) {
            FMLLog.log.warn("ServerResourceLoader: could not read {}, leaving its mixin unchanged", TARGET, e);
            return null;
        }
    }

    /**
     * @param craftingHelper the bytes of {@code CraftingHelper}, or null when it could not be read
     * @return the name the lambda has here, {@link #FORGE_NAME} when that is still it, or null when the class has no
     *         such lambda or more than one
     */
    static String lambdaName(byte[] craftingHelper) {
        if (craftingHelper == null) {
            return null;
        }
        ClassNode node = new ClassNode();
        new ClassReader(craftingHelper)
                .accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        String found = null;
        for (MethodNode method : node.methods) {
            if (!method.name.startsWith(NAME_PREFIX) || !method.desc.startsWith(PARAMETERS)) {
                continue;
            }
            if (method.name.equals(FORGE_NAME)) {
                return FORGE_NAME;
            }
            if (found != null) {
                return null;
            }
            found = method.name;
        }
        return found;
    }

    /**
     * @param lambda what {@link #lambdaName(byte[])} answered
     * @return the patched mixin class, or null when it does not mention the Forge name
     */
    static byte[] retarget(byte[] mixinClass, String lambda) {
        ClassNode node = new ClassNode();
        new ClassReader(mixinClass).accept(node, 0);
        if (!MixinAnnotations.replace(node, FORGE_NAME, lambda)) {
            return null;
        }
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }
}
