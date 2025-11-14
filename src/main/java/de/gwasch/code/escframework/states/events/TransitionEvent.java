package de.gwasch.code.escframework.states.events;

import de.gwasch.code.escframework.events.events.AbstractEvent;
import de.gwasch.code.escframework.states.states.State;

/**
 * A {@code TransitionEvent} defines a state transition. It contains the
 * {@link State} object, its new and its old value.
 * 
 * @param <T> the type of the {@code State} value
 */
public class TransitionEvent<T> extends AbstractEvent {

	private State<T> state;
	private T newValue;
	private T oldValue;

	/**
	 * Creates a {@code TransitionEvent}.
	 * @param state the state
	 * @param newvalue the new value
	 * @param oldvalue the old value
	 */
	public TransitionEvent(State<T> state, T newvalue, T oldvalue) {
		setSource(state);
		this.state = state;
		newValue = newvalue;
		oldValue = oldvalue;
	}

//	public TransitionEvent<T> clone() {
//		TransitionEvent<T> clone = new TransitionEvent<>(state, newValue, oldValue);
//		return clone;
//	}

//	public State<T> getState() {
//		return state;
//	}

	/**
	 * Returns the new value of the state.
	 * @return the new value
	 */
	public T getNewValue() {
		return newValue;
	}

	/**
	 * Returns the old value of the state.
	 * @return the old value
	 */
	public T getOldValue() {
		return oldValue;
	}

	public String toString() {
		return state.toString();
	}
}