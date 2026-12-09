package xyz.fftech.unsupported.compat;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks code that only runs on some Minecraft versions. tools/LinkCheck.java skips anything
 * carrying this annotation, so callers must make sure it is only reached on the versions named.
 */
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface VersionGated {
    /** Which Minecraft versions the annotated code is for, in plain words. */
    String value();
}
