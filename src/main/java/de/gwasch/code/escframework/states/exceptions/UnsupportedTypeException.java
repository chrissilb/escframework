package de.gwasch.code.escframework.states.exceptions;

/**
 * {@code UnsupportedTypeException} indicates that a certain type is not supported.
 */
public class UnsupportedTypeException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Constructs an {@code UnsupportedTypeException}.
	 * @param cls the type which is not supported
	 */
	public UnsupportedTypeException(Class<?> cls) {
		super("Type '" + cls.getName() + "' is not supported.");
	}
}
