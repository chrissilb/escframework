package de.gwasch.code.escframework.states.listeners;

import de.gwasch.code.escframework.states.states.State;

/**
 * An {@code ActivityHandler} can block a {@link State} transition.
 * @param <T> the type of the {@code State} value
 */
public interface ActivityHandler<T> {
	
	/**
	 * Accepts the transition or not
	 * @param targetValue the new {@code State} value
	 * @param currentValue the old {@code State} value
	 * @return {@code true} if transition is accepted; otherwise {@code false}
	 */
	boolean activity(T targetValue, T currentValue);
}