package de.gwasch.code.escframework.states.exceptions;

import de.gwasch.code.escframework.states.utils.MaskPool;

/**
 * {@code MaskAlreadyDefinedException} is thrown if a new state mask is already
 * defined.
 * 
 * @see MaskPool
 */
public class MaskAlreadyDefinedException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/**
	 * Creates an instance
	 * @param type the mask type
	 */
	public MaskAlreadyDefinedException(Class<?> type) {
		super("A mask of type '" + type + "' is already defined! " + "A Redefinition is not possible. "
				+ "Maybe the default mask was defined implicitly by using this type.");
	}
}
