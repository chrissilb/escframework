package de.gwasch.code.escframework.events.events;

/**
 * {@code SuspendEvent} is a control event to suspend process events.
 */
public class SuspendEvent extends AbstractEvent {
	
	/**
	 * Pattern event matching events to suspend, or {@code null} to suspend all events.
	 */
	private Event patternEvent;

	/**
	 * Constructs a {@code SuspendEvent}.
	 * 
	 * @param patternEvent defines which events shall be suspended via
	 *                     {@code equals}. {@code null} means all events shall be
	 *                     suspended.
	 */
	public SuspendEvent(Event patternEvent) {
		this.patternEvent = patternEvent;
	}
	
	/**
	 * Constructs a {@code SuspendEvent} to suspend all events.
	 */
	public SuspendEvent() {
		this(null);
	}
	
	public SuspendEvent clone() {
		SuspendEvent clone = new SuspendEvent(patternEvent);
		return clone;
	}
	
	/**
	 * Returns the pattern event which defines via {@code equals} which events shall
	 * be suspended.
	 * 
	 * @return the pattern event
	 */
	public Event getPatternEvent() {
		return patternEvent;
	}
}
