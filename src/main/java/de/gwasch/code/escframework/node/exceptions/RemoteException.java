package de.gwasch.code.escframework.node.exceptions;

public class RemoteException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public RemoteException(String message) {
		super(message);
	}
	
	public RemoteException(String message, Exception cause) {
		super(message, cause);
	}
	
	public RemoteException(Exception cause) {
		super(cause);
	}
}
