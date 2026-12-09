package top.outlands.mod_of_mending.common;

/** Reading a mixin class name, for the config plugins of the two mixin packages. */
final class MixinNames {

    private MixinNames() {
    }

    /**
     * @return the mod a mixin belongs to: the package right under {@code mixin}, whichever of the two mixin packages
     * it is in - {@code compat.mixin.<mod>} or {@code performance.mixin.<mod>}
     */
    static String modOf(String mixinClassName) {
        String[] parts = mixinClassName.split("\\.");

        for (int i = 0; i < parts.length - 1; i++) {
            if (parts[i].equals("mixin")) {
                return parts[i + 1];
            }
        }

        return "";
    }
}
