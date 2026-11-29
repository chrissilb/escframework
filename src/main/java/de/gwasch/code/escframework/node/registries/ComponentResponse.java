package de.gwasch.code.escframework.node.registries;

import java.io.Serializable;

import de.gwasch.code.escframework.node.LifecycleState;

/**
 * Serializable response returned by a remote node indicating whether a
 * requested component is available and optionally its current lifecycle state.
 */
public class ComponentResponse implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Whether the requested component is available on the remote node.
	 */
	private boolean available;
	/**
	 * The current lifecycle state of the component, or {@code null} if unavailable.
	 */
	private LifecycleState currentState;
	
	/**
	 * Constructs a {@code ComponentResponse}.
	 *
	 * @param available {@code true} if the requested component is available
	 */
	public ComponentResponse(boolean available) {
		this(available, null);
	}

	/**
	 * Constructs a {@code ComponentResponse} with lifecycle state information.
	 *
	 * @param available    {@code true} if the requested component is available
	 * @param currentState the current lifecycle state of the component, or {@code null}
	 */
	public ComponentResponse(boolean available, LifecycleState currentState) {
		this.available = available;
		this.currentState = currentState;
	}

	/**
	 * Returns whether the requested component is available.
	 *
	 * @return {@code true} if available
	 */
	public boolean isAvailable() {
		return available;
	}

	/**
	 * Returns the current lifecycle state reported for the component.
	 *
	 * @return the current lifecycle state, or {@code null}
	 */
	public LifecycleState getCurrentState() {
		return currentState;
	}
}
