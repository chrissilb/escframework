package de.gwasch.code.escframework.node.exceptions;

public class ParseException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ParseException(String message) {
		super(message);
	}
	
	public ParseException(String message, Exception cause) {
		super(message, cause);
	}
}
