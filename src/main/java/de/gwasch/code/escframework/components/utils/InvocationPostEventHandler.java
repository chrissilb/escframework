package de.gwasch.code.escframework.components.utils;

import de.gwasch.code.escframework.components.events.InvocationEvent;
import de.gwasch.code.escframework.components.events.ReturnEvent;
import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.listeners.PostEventListener;

/**
 * Provides a {@code PostEventListener} which considers feedback on invocation
 * events via return events.
 */
public class InvocationPostEventHandler implements PostEventListener {

	/**
	 * Creates an {@code InvocationPostEventHandler}.
	 */
	public InvocationPostEventHandler() {

	}

	/**
	 * Handles feedback for an incoming event. If the {@code event} is an
	 * {@code InvocationEvent} which was {@code consumed} or let to a
	 * {@code throwable} it gives feedback via {@code ReturnEvent}. If a
	 * {@code throwable} occurs for other incoming events it becomes thrown.
	 * 
	 * @return {@code true} if not consumed and no throwable present.
	 */
	public boolean onProcess(Object source, Event event, boolean consumed, Object returnValue, Throwable throwable) {

		if (event instanceof InvocationEvent) {

			if (consumed || throwable != null) {
				InvocationEvent ie = (InvocationEvent) event;

				ReturnEvent re = new ReturnEvent(source, ie, returnValue, throwable);
//				processor.process(re);
				InstanceAllocator.getInvocationPN().process(re);
			}
		} else {
			InvocationManager.throwThrowable(throwable);
		}

		return !consumed && throwable == null;
	}
}