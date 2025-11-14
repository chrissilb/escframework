package de.gwasch.code.escframework.events.listeners;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.processors.Processor;

/**
 * The {@code CallbackListener} enables {@link Processor}s to register for the
 * backward communication of process events.
 * 
 * @param <E> the event type considered by the {@code CallbackListener}
 * 
 * @see ProcessListener
 */
public interface CallbackListener<E extends Event> {

	/**
	 * Handles a callback from a successive processor. At the end usually it
	 * provides a callback to a precedent processor.
	 * 
	 * @param event the current event
	 * @param success indicates if the event processing was successful
	 * @see Processor
	 */
	void finish(E event, boolean success);
}