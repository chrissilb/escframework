package de.gwasch.code.escframework.states.states;

/**
 * {@code ISState} is an {@link AbstractISState} where {@code strivedState} is a
 * {@link SimpleState}.
 * 
 * @param <T> the type of the {@code State} value
 * 
 * @see SharedISState
 */
public class ISState<T extends Enum<T>> extends AbstractISState<T> {

	/**
	 * Constructs an integrated strived state and creates a {@link SimpleState} as
	 * strived state.
	 * 
	 * @param stateType the class of the type of the {@code State} value
	 * @param name      the state name
	 */
	public ISState(Class<T> stateType, String name) {
		super(stateType, name, new SimpleState<T>(stateType, name));

	}
}