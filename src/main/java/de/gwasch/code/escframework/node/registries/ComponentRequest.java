package de.gwasch.code.escframework.node.registries;

import java.io.Serializable;

/**
 * Serializable request sent to a {@link RemoteRegistry} to check availability of
 * a named component.
 */
public class ComponentRequest implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	 * Qualified name of the requested component.
	 */
	private String name;
	
	/**
	 * Constructs a {@code ComponentRequest} for the specified component name.
	 *
	 * @param name the qualified component name
	 */
	public ComponentRequest(String name) {
		this.name = name;
	}
	
	/**
	 * Returns the requested component name.
	 *
	 * @return the component name
	 */
	public String getName() {
		return name;
	}
	
}
