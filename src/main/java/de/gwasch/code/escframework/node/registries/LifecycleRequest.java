package de.gwasch.code.escframework.node.registries;

import java.io.Serializable;

import de.gwasch.code.escframework.node.LifecycleState;

/**
 * Serializable request sent to a remote node to query or transition the
 * {@link LifecycleState} of a named component.
 */
public class LifecycleRequest implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Qualified name of the target component.
	 */
	private String componentName;
	/**
	 * Requested target lifecycle state, or {@code null} to query the current state.
	 */
	private LifecycleState targetState;

	/**
	 * Constructs a {@code LifecycleRequest} querying the current lifecycle state.
	 *
	 * @param componentName the qualified component name
	 */
	public LifecycleRequest(String componentName) {
		this(componentName, null);
	}

	/**
	 * Constructs a {@code LifecycleRequest} requesting a transition to {@code targetState}.
	 *
	 * @param componentName the qualified component name
	 * @param targetState   the target lifecycle state, or {@code null} to query only
	 */
	public LifecycleRequest(String componentName, LifecycleState targetState) {
		this.componentName = componentName;
		this.targetState = targetState;
	}

	/**
	 * Returns the qualified component name.
	 *
	 * @return the component name
	 */
	public String getComponentName() {
		return componentName;
	}

	/**
	 * Returns the requested target lifecycle state, or {@code null} for a query.
	 *
	 * @return the target lifecycle state, or {@code null}
	 */
	public LifecycleState getTargetState() {
		return targetState;
	}
}
