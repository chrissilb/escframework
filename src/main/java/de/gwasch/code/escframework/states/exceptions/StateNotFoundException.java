package de.gwasch.code.escframework.states.exceptions;

/**
 * Indicates that a certain state is not covered by the applied state mask.
 */
public class StateNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	/**
	 * Constructs a {@code StateNotFoundException}.
	 * @param state the state was cannot be found
	 */
	public StateNotFoundException(Object state) {
		super("No adapted state found for '" + state + "'!");
	}
}
