package de.gwasch.code.escframework.states.states;

import de.gwasch.code.escframework.events.listeners.EventListener;
import de.gwasch.code.escframework.states.events.TransitionEvent;
import de.gwasch.code.escframework.states.listeners.ActivityHandler;
import de.gwasch.code.escframework.states.transitionmodes.TransitionMode;

/**
 * A {@code CompositeState} delegates all {@code State} methods to
 * {@link #getRootState()}.
 * 
 * @param <T> the type of the {@code State} value
 */
public abstract class CompositeState<T> extends State<T> {

	/**
	 * Creates a {@code CompositeState}.
	 * 
	 * @param stateType the class of the state type
	 * @param name      the state name
	 */
	public CompositeState(Class<T> stateType, String name) {
		super(stateType, name);
	}

	/**
	 * Returns the root state.
	 * @return the root state
	 */
	protected abstract State<T> getRootState();

	public ActivityHandler<T> getActivityListener() {
		return getRootState().getActivityListener();
	}

	public void setActivityHandler(ActivityHandler<T> handler) {
		getRootState().setActivityHandler(handler);
	}

	public TransitionMode<T> getTransitionMode() {
		return getRootState().getTransitionMode();
	}

	public void setTransitionMode(TransitionMode<T> mode) {
		getRootState().setTransitionMode(mode);
	}

	/**
	 * Returns whether the transactional rollback mode is enabled on the root state.
	 *
	 * @return {@code true} if transaction mode is enabled
	 */
	public boolean isTransactionMode() {
		return getRootState().isTransactionMode();
	}

	/**
	 * Enables or disables the transactional rollback mode on the root state.
	 *
	 * @param transactionMode {@code true} to roll back completed sequential steps on failure
	 */
	public void setTransactionMode(boolean transactionMode) {
		getRootState().setTransactionMode(transactionMode);
	}

	public String getName() {
		return getRootState().getName();
	}

	public T getValue() {
		return getRootState().getValue();
	}

	public void setValue(T value) {
		getRootState().setValue(value);
	}

	public void registerTransitionListener(EventListener<TransitionEvent<T>> listener) {
		getRootState().registerTransitionListener(listener);
	}

	public void unregisterTransitionListener(EventListener<TransitionEvent<T>> listener) {
		getRootState().unregisterTransitionListener(listener);
	}

	public void fireTransitionEvents() {
		getRootState().fireTransitionEvents();
	}
}