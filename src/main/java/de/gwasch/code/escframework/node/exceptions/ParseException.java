package de.gwasch.code.escframework.node.exceptions;

/**
 * Unchecked exception thrown when parsing a node configuration fails.
 */
public class ParseException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a {@code ParseException} with the specified detail message.
	 *
	 * @param message the detail message
	 */
	public ParseException(String message) {
		super(message);
	}
	
	/**
	 * Constructs a {@code ParseException} with the specified detail message and cause.
	 *
	 * @param message the detail message
	 * @param cause   the underlying cause
	 */
	public ParseException(String message, Exception cause) {
		super(message, cause);
	}
}
