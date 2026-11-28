package de.gwasch.code.escframework.node.registries;

import java.util.HashMap;
import java.util.Map;

import de.gwasch.code.escframework.node.IComponentManager;

/**
 * Singleton registry holding {@link IComponentManager} instances hosted on the
 * local node.
 */
public class LocalRegistry {

	private Map<String, IComponentManager> componentManagers;
	
	private static LocalRegistry theInstance = null;
	
	/**
	 * Returns the singleton {@code LocalRegistry} instance.
	 *
	 * @return the singleton instance
	 */
	public static synchronized LocalRegistry getInstance() {
		if (theInstance == null) {
			theInstance = new LocalRegistry();
		}
		
		return theInstance;
	}
	
	private LocalRegistry() {
		componentManagers = new HashMap<>();
	}
	
	/**
	 * Registers a component manager under its qualified name.
	 *
	 * @param name the qualified component name
	 * @param cm   the component manager
	 */
	public void register(String name, IComponentManager cm) {
		componentManagers.put(name, cm);
	}
	
	/**
	 * Looks up a locally registered component manager by qualified name.
	 *
	 * @param name the qualified component name
	 * @return the registered {@link IComponentManager}, or {@code null} if absent
	 */
	public IComponentManager find(String name) {
		return componentManagers.get(name);
	}
}
