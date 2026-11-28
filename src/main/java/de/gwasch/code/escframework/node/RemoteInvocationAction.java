package de.gwasch.code.escframework.node;

import java.io.IOException;

import de.gwasch.code.escframework.components.events.InvocationEvent;
import de.gwasch.code.escframework.components.events.ReturnEvent;
import de.gwasch.code.escframework.components.utils.InstanceAllocator;
import de.gwasch.code.escframework.events.events.AbstractAction;

public class RemoteInvocationAction extends AbstractAction {

	private static final long serialVersionUID = 1L;
	private RemoteAction remoteAction;
	private InvocationEvent invocationEvent;
	
	public RemoteInvocationAction(RemoteAction remoteAction) {
		this.remoteAction = remoteAction;
		invocationEvent = null;
	}
	
	public InvocationEvent getEvent() {
		return invocationEvent;
	}
	
	public void setEvent(InvocationEvent event) {
		this.invocationEvent = event;
	}
	
	public boolean execute() {
		InstanceAllocator.getInvocationPN().process(invocationEvent);
		ReturnEvent re = InstanceAllocator.getInvocationManager().pureInvoke(null, invocationEvent);
		
		try {
			remoteAction.sendMessage(re);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return true;
	}

}
