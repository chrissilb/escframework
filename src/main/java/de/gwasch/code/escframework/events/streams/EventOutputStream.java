package de.gwasch.code.escframework.events.streams;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.processors.Processor;

/**
 * Utility class to send events to a processor
 * 
 * @param <E> the event type
 */
public class EventOutputStream<E extends Event> {

	private Processor<Event> processor;

	/**
	 * Constructs an {@code EventOutputStream}.
	 * 
	 * @param processor the target processor
	 */
	public EventOutputStream(Processor<Event> processor) {
		this.processor = processor;
	}

	// todo, Exception werfen, wenn fehlgeschlagen
	/**
	 * Method to send events
	 * 
	 * @param event the event
	 */
	public void writeEvent(E event) {
		processor.process(event);
	}
}
