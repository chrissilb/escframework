package de.gwasch.code.escframework.components.exceptions;

import de.gwasch.code.escframework.components.utils.AsteriskType;

/**
 * A {@code MultipleAsteriskInsteadException} indicates that more than one
 * asterisk method with asterisk type INSTEAD_ALL or INSTEAD_ELSE is declared.
 * 
 * @see AsteriskType
 */
public class MultipleAsteriskInsteadException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates an instance.
	 * @param type the class which includes multiple asterisk instead methods
	 */
	public MultipleAsteriskInsteadException(Class<?> type) {
		super("Multiple asterisk instead methods ('type' equals " + AsteriskType.INSTEAD_ALL + " or "
				+ AsteriskType.INSTEAD_ELSE + ") not allowed in class '" + type.getName() + "'.");
	}
}