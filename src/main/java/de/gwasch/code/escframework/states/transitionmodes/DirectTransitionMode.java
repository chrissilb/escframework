package de.gwasch.code.escframework.states.transitionmodes;

import de.gwasch.code.escframework.states.states.State;

/**
 * {@code DirectTransitionMode} is the default {@code TransitionMode} of a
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
	 * Returns {@code targetValue}.
	 */
	public T singleTransition(T targetValue, T currentValue) {
		return targetValue;
	}
}
