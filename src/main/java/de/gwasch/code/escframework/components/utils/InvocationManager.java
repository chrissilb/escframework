package de.gwasch.code.escframework.components.utils;

import de.gwasch.code.escframework.components.events.InvocationEvent;
import de.gwasch.code.escframework.components.events.ReturnEvent;
import de.gwasch.code.escframework.events.streams.EventInputStream;
import de.gwasch.code.escframework.events.streams.EventOutputStream;

/**
 * An {@code InvocationManager} performs a generic method invocation. Thus, it
 * sends an {@link InvocationEvent} and receives a {@link ReturnEvent}.
 */
public class InvocationManager {

	private EventInputStream<ReturnEvent> in;
	private EventOutputStream<InvocationEvent> out;

	/**
	 * Creates an {@code InvocationManager}.
	 */
	public InvocationManager() {
		in = null;
		out = null;
	}

	/**
	 * Sets streams for input and output communication.
	 * 
	 * @param in  the input stream
	 * @param out the output stream
	 */
	public void setStreams(EventInputStream<ReturnEvent> in, EventOutputStream<InvocationEvent> out) {
		this.in = in;
		this.out = out;
	}

	/**
	 * Triggers an invocation event and delivers its return value via a return
	 * event or throws a throwable.
	 * 
	 * @param service         the proxy of a service if it is the entry component of
	 *                        a service, e.g. the first extension of a service; Or
	 *                        {@code null} if it is a service internal delegation.
	 *                        <p>
	 *                        If a service is given it becomes put on the
	 *                        {@link ServiceStack} during the invocation.
	 * @param invocationEvent the invocation event
	 * @return usually a return value based on an return event. Although if the
	 *         return event contains a throwable this gets thrown instead. In case
	 *         the throwable is an application exception it first becomes wrapped
	 *         into a {@link RuntimeException}.
	 */
	public Object invoke(Object service, InvocationEvent invocationEvent) {

		ReturnEvent re = pureInvoke(service, invocationEvent);
		throwThrowable(re.getThrowable());
		return re.getReturnValue();
	}
	
	/**
	 * Triggers an invocation event and returns the resulting {@link ReturnEvent}
	 * without unwrapping its throwable or return value.
	 *
	 * @param service         the proxy of a service if it is the entry component of
	 *                        a service, or {@code null} for internal delegation
	 * @param invocationEvent the invocation event to send
	 * @return the corresponding {@link ReturnEvent}
	 */
	public ReturnEvent pureInvoke(Object service, InvocationEvent invocationEvent) {

		if (service != null) {
			ServiceStack.push(service);
		}

		try {
			out.writeEvent(invocationEvent);
			return in.readEvent();
		} finally {
			if (service != null) {
				Object obj = ServiceStack.poll();
				assert service == obj;
			}
		}
	}

	static void throwThrowable(Throwable throwable) {
		
		if (throwable == null) {
			return;
		}
		
		if (throwable instanceof RuntimeException) {
			RuntimeException rex = (RuntimeException) throwable;
			throw rex;
		} else if (throwable instanceof Error) {
			Error error = (Error) throwable;
			throw error;
		} else {
			throw new RuntimeException(throwable);
		}
	}
}
