package de.gwasch.code.escframework.states.transistionmodes;

import de.gwasch.code.escframework.states.states.State;
import de.gwasch.code.escframework.states.utils.EnumUtil;

/**
 * {@code SequentialTransitionMode} supports for a {@link State} to get a {@code target} value in a step-wise manner.
 * This is only supported for enum types. Interim steps are defined by its ordinal numbers. 
 * 
 * @param <T> the type of the {@code State} value
 */
public class SequentialTransitionMode<T extends Enum<T>> implements TransitionMode<T> {

	/**
	 * Creates a {@code SequentialTransitionMode}.
	 */
	public SequentialTransitionMode() {	
	}
	
	/**
	 * Returns the next higher or lower {@code enum} value to reach the {@code targetValue} based on the {@code currentValue}.
	 */
	public T singleTransition(T targetValue, T currentValue) {
		int r = currentValue.compareTo(targetValue);

		if (r < 0) {
			return EnumUtil.increment(currentValue);
		}

		if (r > 0) {
			return EnumUtil.decrement(currentValue);
		}

		return currentValue;
	}
}
