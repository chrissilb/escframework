package de.gwasch.code.escframework.components.exceptions;

import de.gwasch.code.escframework.components.annotations.Rule;

/**
 * Indicates an invalid rule annotation.
 */
public class InvalidRuleAnnotationException extends RuntimeException {

	private static final long serialVersionUID = 1L;
		
	/**
	 * Creates an instance.
	 * @param type the invalid type foreseen to be a rule annotation type
	 */
	public InvalidRuleAnnotationException(Class<?> type) {
		super("Invalid Rule annotation '" + type.getName() + "'. Rule annotations must be annotated by '" + Rule.class.getName() + "'.");
	}
}