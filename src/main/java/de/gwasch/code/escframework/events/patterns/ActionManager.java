package de.gwasch.code.escframework.events.patterns;

import de.gwasch.code.escframework.events.events.Event;

/**
 * An {@code ActionManager} handles action events in the context of a {@code PatternMatcher}. 
 */
public interface ActionManager {
	
	/**
	 * Triggers an action event.
	 * @param actionEvent the event
	 */
	void process(Event actionEvent);
}
