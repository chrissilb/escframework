package de.gwasch.code.escframework.events.patterns;

import de.gwasch.code.escframework.events.events.Event;

/**
 * An {@code EventControl} handles incoming events from the
 * {@code PatternMatcher}.
 */
public interface EventControl {

	/**
	 * Returns the name of the event control type.
	 * 
	 * @return the name of the event control type
	 */
	String getTypeName();

	/**
	 * Handles incoming events.
	 * 
	 * @param event the incoming event
	 * @return if the event was consumed, i.e. it shall not be forwarded to further
	 *         event processors by the serving {@code Distributor}.
	 */
	boolean onEvent(Event event);
}