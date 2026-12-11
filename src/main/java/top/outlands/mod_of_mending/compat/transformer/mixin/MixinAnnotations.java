package top.outlands.mod_of_mending.compat.transformer.mixin;

import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.List;

/**
 * The edits to annotation values which mixin patches share.
 */
public final class MixinAnnotations {

    private MixinAnnotations() {
    }

    /**
     * Replaces every value equal to {@code from} in the annotations on the methods of {@code mixinClass}, which is
     * how a name written for another build of a class is pointed at the one which is here. Nested annotations (the
     * {@code @At} inside a {@code @Redirect}, say) are not visited.
     *
     * @return whether anything was replaced
     */
    public static boolean replace(ClassNode mixinClass, String from, String to) {
        boolean replaced = false;
        for (MethodNode method : mixinClass.methods) {
            replaced |= replace(method.visibleAnnotations, from, to);
            replaced |= replace(method.invisibleAnnotations, from, to);
        }
        return replaced;
    }

    @SuppressWarnings("unchecked")
    private static boolean replace(List<AnnotationNode> annotations, String from, String to) {
        if (annotations == null) {
            return false;
        }
        boolean replaced = false;
        for (AnnotationNode annotation : annotations) {
            if (annotation.values == null) {
                continue;
            }
            // The values are one flat list of name, value, name, value, ...; a value is a String, a boxed
            // primitive, an AnnotationNode or a List of those.
            for (int i = 0; i + 1 < annotation.values.size(); i += 2) {
                Object value = annotation.values.get(i + 1);
                if (value instanceof String text) {
                    if (text.equals(from)) {
                        annotation.values.set(i + 1, to);
                        replaced = true;
                    }
                } else if (value instanceof List<?> list) {
                    for (int j = 0; j < list.size(); j++) {
                        if (from.equals(list.get(j))) {
                            ((List<Object>) list).set(j, to);
                            replaced = true;
                        }
                    }
                }
            }
        }
        return replaced;
    }
}
