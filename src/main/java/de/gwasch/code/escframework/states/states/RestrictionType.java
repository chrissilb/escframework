package de.gwasch.code.escframework.states.states;

/**
 * {@code RestrictionType} defines the way of adjusting the exposed state for a
 * {@link StrivingState}.
 */
public enum RestrictionType {
	/**
	 * Indicates for a start transition the maximum of strived and start restrictive
	 * state and for a stop transition the minimum of strived and stop restrictive
	 * state
	 */
	OFFENSIVE,

	/**
	 * Indicates for a start transition the minimum of strived and start restrictive
	 * state and for a stop transition the maximum of strived and stop restrictive
	 * state
	 */
	DEFENSIVE
}
