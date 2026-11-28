package de.gwasch.code.escframework.states.transistionmodes;

import de.gwasch.code.escframework.states.states.State;

/**
 * {@code DirectTranstionMode} is the default {@code TransitionMode} of a
 * {@link State}. State transitions occur immediately without interim steps.
 * 
 * @param <T> the type of the {@code State} value
 */
public class DirectTransitionMode<T> implements TransitionMode<T> {

	/**
	 * Creates a {@code DirectTransitionMode}.
	 */
	public DirectTransitionMode() {
	}

	/**
	 * Returns {@code target}.
	 */
	public T singleTransition(T targetValue, T currentValue) {
		return targetValue;
	}
}
