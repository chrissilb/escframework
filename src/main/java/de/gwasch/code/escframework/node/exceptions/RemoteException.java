package de.gwasch.code.escframework.node.exceptions;

/**
 * Unchecked exception thrown when remote component lookup or communication fails.
 */
public class RemoteException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Constructs a {@code RemoteException} with the specified detail message.
	 *
	 * @param message the detail message
	 */
	public RemoteException(String message) {
		super(message);
	}
	
	/**
	 * Constructs a {@code RemoteException} with the specified detail message and cause.
	 *
	 * @param message the detail message
	 * @param cause   the underlying cause
	 */
	public RemoteException(String message, Exception cause) {
		super(message, cause);
	}
	
	/**
	 * Constructs a {@code RemoteException} wrapping the given cause.
	 *
	 * @param cause the underlying cause
	 */
	public RemoteException(Exception cause) {
		super(cause);
	}
}
