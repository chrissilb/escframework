package de.gwasch.code.escframework.node;

import de.gwasch.code.escframework.node.registries.LifecycleRequest;
import de.gwasch.code.escframework.node.registries.LifecycleResponse;
import de.gwasch.code.escframework.node.registries.RemoteRegistry;
import de.gwasch.code.escframework.states.states.ISState;
import de.gwasch.code.escframework.states.transitionmodes.SequentialTransitionMode;

/**
 * {@link IComponentManager} proxy representing a component hosted on a remote node.
 */
public class RemoteComponentManager implements IComponentManager {

	private final RemoteRegistry remoteRegistry;
	private final String componentName;
	private final ISState<LifecycleState> lifecycleState;
	private final IComponent componentProxy;
	
	/**
	 * Constructs a {@code RemoteComponentManager} backed by the given remote registry
	 * with a default component name and {@link LifecycleState#Deployed} initial state.
	 *
	 * @param remoteRegistry the remote registry handling communication with the remote node
	 */
	public RemoteComponentManager(RemoteRegistry remoteRegistry) {
		this(remoteRegistry, "remote", LifecycleState.Deployed);
	}

	/**
	 * Constructs a {@code RemoteComponentManager} for a named remote component.
	 *
	 * @param remoteRegistry the remote registry handling communication with the remote node
	 * @param componentName  the qualified name of the remote component
	 * @param initialState   the initial lifecycle state reported by the remote node, or {@code null}
	 */
	public RemoteComponentManager(RemoteRegistry remoteRegistry, String componentName, LifecycleState initialState) {
		this.remoteRegistry = remoteRegistry;
		this.componentName = componentName;

		this.lifecycleState = new ISState<>(LifecycleState.class, componentName + ".lfs");
		this.lifecycleState.setTransitionMode(new SequentialTransitionMode<>());
		this.lifecycleState.setValue(initialState != null ? initialState : LifecycleState.Deployed);
		this.lifecycleState.setActivityHandler((targetValue, currentValue) -> {
			LifecycleResponse resp = (LifecycleResponse) this.remoteRegistry
					.sendRequest(new LifecycleRequest(this.componentName, targetValue));
			return resp.isSuccess();
		});

		this.componentProxy = new IComponent() {
			@Override
			public boolean initialize() {
				return sendTransition(LifecycleState.Initialized);
			}

			@Override
			public boolean activate() {
				return sendTransition(LifecycleState.Active);
			}

			@Override
			public boolean deactivate() {
				return sendTransition(LifecycleState.Initialized);
			}

			@Override
			public boolean deinitialize() {
				return sendTransition(LifecycleState.Created);
			}

			private boolean sendTransition(LifecycleState targetState) {
				LifecycleResponse resp = (LifecycleResponse) RemoteComponentManager.this.remoteRegistry
						.sendRequest(new LifecycleRequest(RemoteComponentManager.this.componentName, targetState));
				return resp.isSuccess();
			}
		};
	}

	/**
	 * Returns the qualified name of the remote component.
	 *
	 * @return the qualified component name
	 */
	public String getComponentName() {
		return componentName;
	}
	
	public ISState<LifecycleState> getLifecycleState() {
		return lifecycleState;
	}

	public IComponent getComponent() {
		return componentProxy;
	}
}
