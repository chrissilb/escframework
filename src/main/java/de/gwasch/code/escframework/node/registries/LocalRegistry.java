package de.gwasch.code.escframework.node.registries;

import java.util.HashMap;
import java.util.Map;

import de.gwasch.code.escframework.node.IComponentManager;

public class LocalRegistry {

	private Map<String, IComponentManager> componentManagers;
	
	private static LocalRegistry theInstance = null;
	
	public static LocalRegistry getInstance() {
		if (theInstance == null) {
			theInstance = new LocalRegistry();
		}
		
		return theInstance;
	}
	
	private LocalRegistry() {
		componentManagers = new HashMap<>();
	}
	
	public void register(String name, IComponentManager cm) {
		componentManagers.put(name, cm);
	}
	
	public IComponentManager find(String name) {
		return componentManagers.get(name);
	}
}
