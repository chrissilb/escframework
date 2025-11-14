package de.gwasch.code.escframework.events.listeners;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.processors.Dispatcher;

/**
 * The {@code EventListener} allows to register for process events at a
 * {@link Dispatcher}.
 * 
 * @param <E> the event type considered by the {@code EventListener}
 */
public interface EventListener<E extends Event> {

	/**
	 * Informs about a Dispatcher's process() invocation.
	 * 
	 * @param event the event
	 * @return if the event shall be forwarded to further processors
	 */
	boolean onProcess(E event);

	/**
	 * Informs about a Dispatcher's finish() invocation.
	 * 
	 * @param event   the event
	 * @param success indicates if the event processing was successful
	 */
	void onFinish(E event, boolean success);
}