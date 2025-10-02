package de.gwasch.code.escframework.components.exceptions;

/**
 * Indicates an unknown component type
 */
public class UnknownTypeException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates an instance.
	 * 
	 * @param type the unknown type
	 */
	public UnknownTypeException(Class<?> type) {
		this(type, null);
	}

	/**
	 * Creates an instance.
	 * 
	 * @param type  the unknown type
	 * @param cause the exception cause
	 */
	public UnknownTypeException(Class<?> type, Throwable cause) {
		super("Type '" + type + "' unknown.", cause);
	}
}
