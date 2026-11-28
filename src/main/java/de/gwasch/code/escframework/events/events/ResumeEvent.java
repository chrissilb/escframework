package de.gwasch.code.escframework.events.events;

/**
 * {@code ResumeEvent} is a control event to resume suspended process events.
 */
public class ResumeEvent extends AbstractEvent {
	
	/**
	 * Pattern event matching events to resume, or {@code null} to resume all events.
	 */
	private Event patternEvent;
	
	/**
	 * Constructs a {@code ResumeEvent}.
	 * 
	 * @param patternEvent defines which events shall be resumed via
	 *                     {@code equals}. {@code null} means all events shall be
	 *                     resumed.
	 */
	public ResumeEvent(Event patternEvent) {
		this.patternEvent = patternEvent;
	}
	
	/**
	 * Constructs a {@code ResumeEvent} to resume all events.
	 */
	public ResumeEvent() {
		this(null);
	}
	
	public ResumeEvent clone() {
		ResumeEvent clone = new ResumeEvent(patternEvent);
		return clone;
	}
	
	/**
	 * Returns the pattern event which defines via {@code equals} which events shall
	 * be resumed.
	 * 
	 * @return the pattern event
	 */
	public Event getPatternEvent() {
		return patternEvent;
	}
}
