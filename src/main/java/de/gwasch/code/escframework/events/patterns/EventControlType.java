package de.gwasch.code.escframework.events.patterns;

import java.util.ArrayList;
import java.util.List;

/**
 * A {@code EventControlType} contains a list of {@link EventControl}s. A
 * {@link PatternMatcher} distributes incoming events to event controls grouped
 * and ordered by {@code EventControlType}s.
 */

public class EventControlType {

	private String name;
	private List<EventControl> eventControls;

	/**
	 * Creates an {@code EventControlType}.
	 * 
	 * @param name the name
	 */
	public EventControlType(String name) {
		this.name = name;
		eventControls = new ArrayList<>();
	}

	/**
	 * Returns its name.
	 * 
	 * @return its name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Adds an event control.
	 * 
	 * @param eventControl an event control
	 */
	public void addEventControl(EventControl eventControl) {
		eventControls.add(eventControl);
	}

	/**
	 * Removes an event control.
	 * 
	 * @param eventControl then event control
	 */
	public void removeEventControl(EventControl eventControl) {
		eventControls.remove(eventControl);
	}

	/**
	 * Returns the event controls.
	 * 
	 * @return the event controls
	 */
	public List<EventControl> getEventControls() {
		return eventControls;
	}

	public String toString() {
		return name;
	}
}
