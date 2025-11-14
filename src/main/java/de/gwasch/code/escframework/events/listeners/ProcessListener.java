package de.gwasch.code.escframework.events.listeners;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.processors.Processor;

/**
 * {@code ProcessListener} enables {@link Processor}s to register for the
 * forward communication of process events.
 * 
 * @param <E> the event type considered by the {@code ProcessListener}
 * 
 * @see Processor
 * @see CallbackListener
 */
public interface ProcessListener<E extends Event> {

	/**
	 * Implements the event processing. At the end usually it either forwards to a
	 * successive processor or it provides a callback to a precedent processor.
	 * 
	 * @param event the current event
	 * @see Processor
	 */
	void process(E event);
}