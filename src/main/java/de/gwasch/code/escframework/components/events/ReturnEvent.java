package de.gwasch.code.escframework.components.events;

import de.gwasch.code.escframework.events.events.AbstractEvent;

/**
 * A {@code ReturnEvent} gives feedback to an {@link InvocationEvent}.
 */
public class ReturnEvent extends AbstractEvent {

	private static final long serialVersionUID = 1L;

	/**
	 * The causal invocation event.
	 */
	private InvocationEvent invocationEvent;
	/**
	 * The return value produced by the invocation, or {@code null}.
	 */
	private Object returnValue;
	/**
	 * A throwable raised during invocation, or {@code null}.
	 */
	private Throwable throwable;
	
	/**
	 * Creates a {@code ReturnEvent}.
	 * @param source usually a component implemented via dynamic proxy
	 * @param invocationEvent the causal invocation event
	 * @param returnValue the return value
	 * @param throwable a potential throwable as a feedback
	 */
	public ReturnEvent(Object source, InvocationEvent invocationEvent, Object returnValue, Throwable throwable) {
		setSource(source);
		this.invocationEvent = invocationEvent;
		this.returnValue = returnValue;
		this.throwable = throwable;
	}
	
	/**
	 * Creates a {@code ReturnEvent}.
	 * @param source usually a component implemented via dynamic proxy
	 * @param invocationEvent the causal invocation event
	 */
	public ReturnEvent(Object source, InvocationEvent invocationEvent) {
		this(source, invocationEvent, null, null);
	}
		
//	public InvocationEvent getInvocationEvent() {
//		return invocationEvent;
//	}
	
	/**
	 * Returns the return value.
	 * @return the return value
	 */
	public Object getReturnValue() {
		return returnValue;
	}
	
	/**
	 * Returns the throwable.
	 * @return the throwable
	 */
	public Throwable getThrowable() {
		return throwable;
	}
	
	public boolean equals(Object obj) {
		if (! (obj instanceof ReturnEvent)) {
			return false;
		}
		
		ReturnEvent cmp = (ReturnEvent)obj;
				
		boolean ret = getSource().equals(cmp.getSource());
		ret &= invocationEvent == cmp.invocationEvent;
		return ret;
	}
	
	public int hashCode() {
		return getSource().hashCode() ^ invocationEvent.objectHashCode();
	}
}
