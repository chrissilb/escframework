package de.gwasch.code.escframework.components.exceptions;

import java.lang.reflect.Field;

/**
 * Indicates that an expansion fields shall be applied but it is null.
 */
public class NullExpansionException extends RuntimeException {

	private static final long serialVersionUID = 1L;
		
	/**
	 * Creates an instance.
	 * @param expField the expansion field
	 */
	public NullExpansionException(Field expField) {
		super("Expansion '" + expField + "' is null.");
	}
}
