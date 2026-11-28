package de.gwasch.code.escframework.node;

import de.gwasch.code.escframework.node.registries.RemoteRegistry;
import de.gwasch.code.escframework.states.states.ISState;

/**
 * {@link IComponentManager} proxy representing a component hosted on a remote node.
 */
public class RemoteComponentManager implements IComponentManager {

	private RemoteRegistry remoteRegistry;
	
	/**
	 * Constructs a {@code RemoteComponentManager} backed by the given remote registry.
	 *
	 * @param remoteRegistry the remote registry handling communication with the remote node
	 */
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
