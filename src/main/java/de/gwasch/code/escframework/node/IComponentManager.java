package de.gwasch.code.escframework.node;

import de.gwasch.code.escframework.states.states.ISState;

public interface IComponentManager {
	ISState<LifecycleState> getLifecycleState();
	IComponent getComponent();
}
