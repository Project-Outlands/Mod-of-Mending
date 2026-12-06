package top.outlands.mod_of_mending.common.autocover;

import java.util.function.Function;
import java.util.function.Predicate;

/**
 * One recognised crash shape: how to recognise it, and which universal patch (if any) can be taught about it.
 *
 * <p>{@code patch == null} means the shape is only worth explaining in the crash report - either it needs a JVM flag,
 * or the universal patch physically cannot help.
 *
 * <p>{@code culpritFrom} is for the shapes whose crash names the class to patch itself. The class is then the subject
 * of the crash and not one of its frames, so walking the stack cannot find it - and for a patch that rewrites most
 * classes it would find an arbitrary one. The framework still verifies the named class with the patch's own
 * transformer before it is written to the config.
 */
public record CrashRule(String id, String description, Predicate<Diagnosis> matches, UniversalPatch patch,
        String hint, Function<Diagnosis, String> culpritFrom) {

    public static CrashRule auto(String id, String description, Predicate<Diagnosis> matches, UniversalPatch patch) {
        return new CrashRule(id, description, matches, patch, null, null);
    }

    /** A rule whose crash names the class to patch itself. */
    public static CrashRule auto(String id, String description, Predicate<Diagnosis> matches, UniversalPatch patch,
            Function<Diagnosis, String> culpritFrom) {
        return new CrashRule(id, description, matches, patch, null, culpritFrom);
    }

    public static CrashRule hint(String id, String description, Predicate<Diagnosis> matches, String hint) {
        return new CrashRule(id, description, matches, null, hint, null);
    }

    public boolean autoAdds() {
        return this.patch != null;
    }

    /** @return the class this rule names itself, or {@code null} when it does not name one */
    public String namedCulprit(Diagnosis diagnosis) {
        return this.culpritFrom == null ? null : this.culpritFrom.apply(diagnosis);
    }
}
