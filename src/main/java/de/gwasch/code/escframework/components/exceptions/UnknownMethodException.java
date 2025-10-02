package de.gwasch.code.escframework.components.exceptions;

/**
 * Indicates that a method is unknown.
 */
public class UnknownMethodException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Creates an instance.
	 * @param methodSignature the signature of the unknown method
	 */
	public UnknownMethodException(String methodSignature) {
		super("Method '" + methodSignature + "' unknown.");
	}
}
