package top.outlands.mod_of_mending.common;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import top.outlands.mod_of_mending.config.ModOfMendingConfig;

/**
 * The config plugin of the performance mixin config: which of its mixins apply, decided by the mod they patch.
 *
 * <p>Kept apart from {@link ModOfMendingMixinConfigPlugin} on purpose - a compatibility patch and a performance
 * patch are turned off for different reasons, and a pack maker reading the config should be able to tell them
 * apart without reading the code.
 */
public class PerformanceMixinConfigPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return switch (MixinNames.modOf(mixinClassName)) {
            case "thaumcraft" -> ModOfMendingConfig.performanceConfig.indexThaumcraftRecipes
                    && ModOfMending.isModVersion("thaumcraft", "1.12.2-6.1.BETA26");
            default -> true;
        };
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
