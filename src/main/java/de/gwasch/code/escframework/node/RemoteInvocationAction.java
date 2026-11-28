package de.gwasch.code.escframework.node;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.gwasch.code.escframework.components.events.InvocationEvent;
import de.gwasch.code.escframework.components.events.ReturnEvent;
import de.gwasch.code.escframework.components.utils.InstanceAllocator;
import de.gwasch.code.escframework.events.events.AbstractAction;

/**
 * Action that executes a remote {@link InvocationEvent} locally and sends the
 * resulting {@link ReturnEvent} back through a {@link RemoteAction}.
 */
public class RemoteInvocationAction extends AbstractAction {

	private static final Logger LOG = LoggerFactory.getLogger(RemoteInvocationAction.class);
	private static final long serialVersionUID = 1L;
	/**
	 * The remote action used to transmit the return event back to the caller.
	 */
	private RemoteAction remoteAction;
	/**
	 * The invocation event to execute locally.
	 */
	private InvocationEvent invocationEvent;
	
	/**
	 * Constructs a {@code RemoteInvocationAction} for the given {@link RemoteAction}.
	 *
	 * @param remoteAction the remote connection handler
	 */
	public RemoteInvocationAction(RemoteAction remoteAction) {
		this.remoteAction = remoteAction;
		invocationEvent = null;
	}
	
	/**
	 * Returns the invocation event to be executed.
	 *
	 * @return the invocation event
	 */
	public InvocationEvent getEvent() {
		return invocationEvent;
	}
	
	/**
	 * Sets the invocation event to be executed.
	 *
	 * @param event the invocation event
	 */
	public void setEvent(InvocationEvent event) {
		this.invocationEvent = event;
	}
	
	public boolean execute() {
		InstanceAllocator.getInvocationPN().process(invocationEvent);
		ReturnEvent re = InstanceAllocator.getInvocationManager().pureInvoke(null, invocationEvent);
		
		try {
			remoteAction.sendMessage(re);
		} catch (IOException e) {
			LOG.error("Failed to send remote return event", e);
		}
		return true;
	}

}
