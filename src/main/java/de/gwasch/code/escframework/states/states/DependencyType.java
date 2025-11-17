package de.gwasch.code.escframework.states.states;

/**
 * {@code DependencyType} defines if depending states become actively adjusted
 * or not.
 */
public enum DependencyType {
	/**
	 * Depending states become actively adjusted.
	 */
	Active,
	/**
	 * Depending states become not actively adjusted, i.e. the state needs to wait
	 * until the depending states fulfill its expectations.
	 */
	Passive
}
