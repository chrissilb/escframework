package de.gwasch.code.escframework.node.registries;

import java.io.Serializable;

/**
 * Serializable response returned by a remote node indicating whether a
 * requested component is available.
 */
public class ComponentResponse implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Whether the requested component is available on the remote node.
	 */
	private boolean available;
	
	/**
	 * Constructs a {@code ComponentResponse}.
	 *
	 * @param available {@code true} if the requested component is available
	 */
	public ComponentResponse(boolean available) {
		this.available = available;
	}

	/**
	 * Returns whether the requested component is available.
	 *
	 * @return {@code true} if available
	 */
	public boolean isAvailable() {
		return available;
	}
	
}
