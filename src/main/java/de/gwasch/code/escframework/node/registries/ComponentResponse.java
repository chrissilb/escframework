package de.gwasch.code.escframework.node.registries;

import java.io.Serializable;

public class ComponentResponse implements Serializable {

	private static final long serialVersionUID = 1L;
	private boolean available;
	
	public ComponentResponse(boolean available) {
		this.available = available;
	}

	public boolean isAvailable() {
		return available;
	}
	
}
