package de.gwasch.code.escframework.node.registries;

import java.io.Serializable;

public class ComponentRequest implements Serializable {

	private static final long serialVersionUID = 1L;
	private String name;
	
	public ComponentRequest(String name) {
		this.name = name;
	}
	
	public String getName() {
		return name;
	}
	
}
