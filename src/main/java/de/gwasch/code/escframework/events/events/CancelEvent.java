package de.gwasch.code.escframework.events.events;

/**
 * {@code CancelEvent} is a control event to cancels process events.
 */
public class CancelEvent extends AbstractEvent {

	/**
	 * Pattern event matching events to cancel, or {@code null} to cancel all events.
	 */
	private Event patternEvent;

	/**
	 * Constructs a {@code CancelEvent}.
	 * 
	 * @param patternEvent defines which events shall be cancelled via
	 *                     {@code equals}. {@code null} means all events shall be
	 *                     cancelled.
	 */
	public CancelEvent(Event patternEvent) {
		this.patternEvent = patternEvent;
	}

	/**
	 * Constructs a {@code CancelEvent} to cancel all events.
	 */
	public CancelEvent() {
		this(null);
	}

	public CancelEvent clone() {
		CancelEvent clone = new CancelEvent(patternEvent);
		return clone;
	}

	/**
	 * Returns the pattern event which defines via {@code equals} which events shall
	 * be cancelled.
	 * 
	 * @return the pattern event
	 */
	public Event getPatternEvent() {
		return patternEvent;
	}
}
