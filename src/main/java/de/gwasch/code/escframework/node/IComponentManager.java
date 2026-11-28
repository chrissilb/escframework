package de.gwasch.code.escframework.node;

import de.gwasch.code.escframework.states.states.ISState;

/**
 * Common interface for local and remote component managers exposing lifecycle
 * state and component access.
 */
public interface IComponentManager {
	/**
	 * Returns the lifecycle state of the managed component.
	 *
	 * @return the lifecycle state
	 */
	ISState<LifecycleState> getLifecycleState();

	/**
	 * Returns the managed component instance.
	 *
	 * @return the component instance
	 */
	IComponent getComponent();
}
