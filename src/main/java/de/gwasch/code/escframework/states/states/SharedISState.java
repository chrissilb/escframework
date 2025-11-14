package de.gwasch.code.escframework.states.states;

import de.gwasch.code.escframework.states.aggregations.Aggregation;

/**
 * {@code SharedISState} is an {@link AbstractISState} where
 * {@code strivedState} is an {@link AggregateState}.
 * 
 * @param <T> the type of the {@code State} value
 * 
 * @see ISState
 */
public class SharedISState<T extends Enum<T>> extends AbstractISState<T> {

	/**
	 * Constructs an integrated strived state and creates an {@link AggregateState}
	 * as strived state.
	 * 
	 * @param stateType   the class of the type of the {@code State} value
	 * @param name        the state name
	 * @param aggregation the aggregation function of the aggregate state
	 */
	public SharedISState(Class<T> stateType, String name, Aggregation<T> aggregation) {
		super(stateType, name, new AggregateState<T>(stateType, "shared strived " + name, aggregation));

	}

	/**
	 * Adds a strived state.
	 * 
	 * @param state one strived state
	 */
	public void addStrivedState(State<T> state) {
		AggregateState<T> aggrstrivedstate = (AggregateState<T>) rootState.getStrivedState();
		aggrstrivedstate.addChildState(state);
	}

	/**
	 * Removes a strived state.
	 * 
	 * @param state the state to remove
	 */
	public void removeStrivedState(State<T> state) {
		AggregateState<T> aggrstrivedstate = (AggregateState<T>) rootState.getStrivedState();
		aggrstrivedstate.removeChildState(state);
	}

}