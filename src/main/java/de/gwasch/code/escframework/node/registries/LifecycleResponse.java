package de.gwasch.code.escframework.node.registries;

import java.io.Serializable;

import de.gwasch.code.escframework.node.LifecycleState;

/**
 * Serializable response returned by a remote node for a {@link LifecycleRequest}.
 */
public class LifecycleResponse implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Whether the target component was found and the requested transition succeeded.
	 */
	private boolean success;
	/**
	 * Resulting lifecycle state of the component, or {@code null} if not found.
	 */
	private LifecycleState currentState;

	/**
	 * Constructs a {@code LifecycleResponse}.
	 *
	 * @param success      {@code true} if the query or transition succeeded
	 * @param currentState the resulting lifecycle state, or {@code null}
	 */
	public LifecycleResponse(boolean success, LifecycleState currentState) {
		this.success = success;
		this.currentState = currentState;
	}

	/**
	 * Returns whether the lifecycle operation succeeded.
	 *
	 * @return {@code true} if successful
	 */
	public boolean isSuccess() {
		return success;
	}

	/**
	 * Returns the resulting lifecycle state of the component.
	 *
	 * @return the current lifecycle state, or {@code null}
	 */
	public LifecycleState getCurrentState() {
		return currentState;
	}
}
