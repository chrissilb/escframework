package de.gwasch.code.escframework.node;

import de.gwasch.code.escframework.node.registries.RemoteRegistry;
import de.gwasch.code.escframework.states.states.ISState;

public class RemoteComponentManager implements IComponentManager {

	private RemoteRegistry remoteRegistry;
	
	public RemoteComponentManager(RemoteRegistry remoteRegistry) {
		this.remoteRegistry = remoteRegistry;
	}
	
	public ISState<LifecycleState> getLifecycleState() {
		// TODO Auto-generated method stub
		return null;
	}

	public IComponent getComponent() {
		// TODO Auto-generated method stub
		return null;
	}

}
