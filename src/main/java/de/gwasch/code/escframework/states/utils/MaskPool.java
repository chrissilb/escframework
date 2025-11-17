package de.gwasch.code.escframework.states.utils;

import java.util.HashMap;
import java.util.Map;

import de.gwasch.code.escframework.states.exceptions.MaskAlreadyDefinedException;

/**
 * A {@code MaskPool} has a map of enum types to {@link MaskPair}s containing a
 * start and a stop mask. It uses the Singleton design pattern.
 */
public class MaskPool {
	private static MaskPool theInstance = null;
	Map<Class<?>, MaskPair<?>> maskPool;

	private MaskPool() {
		maskPool = new HashMap<Class<?>, MaskPair<?>>();
	}

	/**
	 * Returns the single {@code MaskPool} instance.
	 * 
	 * @return the instance
	 */
	public static MaskPool getInstance() {
		if (theInstance == null)
			theInstance = new MaskPool();
		return theInstance;
	}

	/**
	 * Creates and adds a {@code null} mask pair for an enum type. This means that
	 * every value is an integrative state.
	 * 
	 * @throws MaskAlreadyDefinedException if the {@code type} is already added
	 * 
	 * @param <T>  the enum type
	 * @param type the class of the enum type
	 */
	public <T extends Enum<T>> void addMaskPair(Class<T> type) {
		if (maskPool.containsKey(type)) {
			throw new MaskAlreadyDefinedException(type);
		}

		maskPool.put(type, null);
	}

	/**
	 * Creates and adds a mask pair for an enum type according to an integrative
	 * state and adds it to the mask pool. For all states lower than the integrative
	 * state the start mask gets the state before the integrative state as and
	 * output state or the the first state if the integrative state is the first
	 * state and the stop mask get the first state. For all other states the start
	 * mask gets the last state and the stop mask the integrative state.
	 * 
	 * @throws MaskAlreadyDefinedException if the {@code type} is already added
	 * 
	 * @param <T>              the enum type
	 * @param type             the class of the enum type
	 * @param integrativeState the integrative state
	 */
	public <T extends Enum<T>> void addMaskPair(Class<T> type, T integrativeState) {
		if (maskPool.containsKey(type)) {
			throw new MaskAlreadyDefinedException(type);
		}

		Mask<T, T> startMask = new Mask<T, T>();
		Mask<T, T> stopMask = new Mask<T, T>();

		T[] stateValues = type.getEnumConstants();
		T firstState = stateValues[0];
		T laststate = stateValues[stateValues.length - 1];
		T beforeIntegrative;

		int idx = integrativeState.ordinal();

		if (integrativeState.equals(firstState)) {
			beforeIntegrative = integrativeState;
		} else {
			beforeIntegrative = stateValues[idx - 1];
		}

		for (T s : stateValues) {

			if (s.compareTo(integrativeState) < 0) {
				startMask.setMaskedValue(s, beforeIntegrative);
				stopMask.setMaskedValue(s, firstState);
			} else {
				startMask.setMaskedValue(s, laststate);
				stopMask.setMaskedValue(s, integrativeState);
			}
		}

		maskPool.put(type, new MaskPair<T>(startMask, stopMask));
	}

	/**
	 * Returns a mask pair of a given type.
	 * 
	 * @param <T>  the enum type
	 * @param type the class of the enum type
	 * @return the mask pair
	 */
	public <T> MaskPair<T> getMaskPair(Class<T> type) {
		@SuppressWarnings("unchecked")
		MaskPair<T> maskPair = (MaskPair<T>) maskPool.get(type);
		return maskPair;
	}

	/**
	 * Checks if a mask pair for a certain type is defined.
	 * 
	 * @param type the class of the enum type
	 * @return {@code true} if the mask pair is defined; otherwise {@code false}
	 */
	public boolean hasMaskPair(Class<?> type) {
		return maskPool.containsKey(type);
	}
}