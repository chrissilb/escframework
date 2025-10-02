package de.gwasch.code.escframework.components.exceptions;

/**
 * {@code InvalidTypeException} is thrown in case of an invalid component type.
 */
public class InvalidTypeException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Creates an {@code InvalidTypeException}.
	 * @param typeName the type name
	 */
	public InvalidTypeException(String typeName) {
		super("Type '" + typeName + "' invalid.");
	}
	
	/**
	 * Creates an {@code InvalidTypeException}.
	 * @param type the type
	 */
	public InvalidTypeException(Class<?> type) {
		this(type.getName());
	}
}