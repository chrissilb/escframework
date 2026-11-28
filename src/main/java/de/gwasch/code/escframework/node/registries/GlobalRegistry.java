package de.gwasch.code.escframework.node.registries;

import java.util.HashMap;
import java.util.Map;

import de.gwasch.code.escframework.node.IComponentManager;
import de.gwasch.code.escframework.node.NodeManager;
import de.gwasch.code.escframework.node.exceptions.RemoteException;

public class GlobalRegistry {

	private Map<String, RemoteRegistry> remoteRegistries;
	
	private static GlobalRegistry theInstance = null;
	
	public static GlobalRegistry getInstance() {
		if (theInstance == null) {
			theInstance = new GlobalRegistry();
		}
		
		return theInstance;
	}
	
	private GlobalRegistry() {
		remoteRegistries = new HashMap<>();
	}
	
	public void addRemoteRegistry(String name, RemoteRegistry rr) {
		remoteRegistries.put(name, rr);
	}
		
	public IComponentManager find(String name) throws RemoteException {
		
		
		int dotIndex = name.lastIndexOf('.');
		String prefix = name.substring(0, dotIndex);
		
		String localName = NodeManager.getInstance().getNode().getName();
		if (prefix.equals(localName)) {
			IComponentManager cm = LocalRegistry.getInstance().find(name);
			return cm;
		}
			
		RemoteRegistry rr = remoteRegistries.get(prefix);
		IComponentManager cm = rr.find(name);
		return cm;
	}
}
