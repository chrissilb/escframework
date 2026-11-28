package de.gwasch.code.escframework.node;

/**
 * Defines the ordered lifecycle states of a component managed within a node.
 */
public enum LifecycleState {
	/**
	 * Component configuration is deployed, but no instance has been created yet.
	 */
	Deployed,
	/**
	 * Component instance has been created.
	 */
	Created,
	/**
	 * Component parameters have been applied and {@link IComponent#initialize()} completed.
	 */
	Initialized,
	/**
	 * Component dependencies have been injected and {@link IComponent#activate()} completed.
	 */
	Active
}
