package de.gwasch.code.escframework.states.utils;

/**
 * A {@code MaskPair} contains two masks, a start mask and a stop mask.
 * 
 * @param <T> the type of the {@code Mask} values
 */
public class MaskPair<T> {
	private Mask<T, T> startMask;
	private Mask<T, T> stopMask;

	/**
	 * Creates a {@code MaskPair}.
	 * 
	 * @param startMask a start mask
	 * @param stopMask  a stop mask
	 */
	public MaskPair(Mask<T, T> startMask, Mask<T, T> stopMask) {
		this.startMask = startMask;
		this.stopMask = stopMask;
	}

	/**
	 * Returns the start mask.
	 * 
	 * @return the start mask
	 */
	public Mask<T, T> getStartMask() {
		return startMask;
	}

	/**
	 * Returns the stop mask.
	 * 
	 * @return the stop mask
	 */
	public Mask<T, T> getStopMask() {
		return stopMask;
	}
}