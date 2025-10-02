package de.gwasch.code.escframework.components.exceptions;

/**
 * {@code InvalidMethodSignatureException} indicates an invalid method signature.
 */
public class InvalidMethodSignatureException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Creates an instance.
	 * @param expectedSignature pattern for the expected method signature
	 */
	public InvalidMethodSignatureException(String expectedSignature) {
		super("Invalid method signature. Expected: " + expectedSignature + ".");
	}
}