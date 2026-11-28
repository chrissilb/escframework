package de.gwasch.code.escframework.node.registries;

import java.util.HashMap;
import java.util.Map;

import de.gwasch.code.escframework.node.IComponentManager;
import de.gwasch.code.escframework.node.NodeManager;
import de.gwasch.code.escframework.node.exceptions.RemoteException;
import de.gwasch.code.escframework.node.model.Node;

/**
 * Singleton registry that routes component lookups between {@link LocalRegistry}
 * and configured {@link RemoteRegistry} instances based on the node name prefix.
 */
public class GlobalRegistry {

	private Map<String, RemoteRegistry> remoteRegistries;
	
	private static GlobalRegistry theInstance = null;
	
	/**
	 * Returns the singleton {@code GlobalRegistry} instance.
	 *
	 * @return the singleton instance
	 */
	public static synchronized GlobalRegistry getInstance() {
		if (theInstance == null) {
			theInstance = new GlobalRegistry();
		}
		
		return theInstance;
	}
	
	private GlobalRegistry() {
		remoteRegistries = new HashMap<>();
	}
	
	/**
	 * Registers a {@link RemoteRegistry} under the given node name.
	 *
	 * @param name the remote node name
	 * @param rr   the remote registry instance
	 */
	public void addRemoteRegistry(String name, RemoteRegistry rr) {
		remoteRegistries.put(name, rr);
	}
		
	/**
	 * Looks up a component manager by its qualified name ({@code <node>.<component>})
	 * in either the local registry or the matching remote registry.
	 *
	 * @param name the qualified component name
	 * @return the matching {@link IComponentManager}, or {@code null} if not found
	 * @throws RemoteException if querying the remote registry fails
	 */
	public IComponentManager find(String name) throws RemoteException {
		if (name == null) {
			return null;
		}
		
		int dotIndex = name.lastIndexOf('.');
		if (dotIndex <= 0) {
			return null;
		}
		
		String prefix = name.substring(0, dotIndex);
		
		Node node = NodeManager.getInstance().getNode();
		if (node != null && prefix.equals(node.getName())) {
			return LocalRegistry.getInstance().find(name);
		}
			
		RemoteRegistry rr = remoteRegistries.get(prefix);
		if (rr == null) {
			return null;
		}
		
		return rr.find(name);
	}
}
