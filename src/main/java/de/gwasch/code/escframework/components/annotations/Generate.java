package de.gwasch.code.escframework.components.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import de.gwasch.code.escframework.events.patterns.PatternMatcher;

/**
 * {@code Generate} is an annotation for methods in method annotations used in
 * components. It is expected that the annotated method returns string value
 * which defines a method name in order to be generated in the component
 * interface.
 * <p>
 * This can be used to generate control methods for the {@link PatternMatcher},
 * e.g. in {@link Tick}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Generate {
}
