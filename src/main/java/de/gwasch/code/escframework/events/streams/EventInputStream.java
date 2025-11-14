package de.gwasch.code.escframework.events.streams;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.listeners.EventAdapter;
import de.gwasch.code.escframework.events.listeners.EventListener;

/**
 * Utility class to receive events from an {@link EventListener}. The class
 * neither provides buffering nor is it thread-safe. This suggests that it is
 * known when a new event is delivered and that it is read via
 * {@link #readEvent()} expecting it in the thread of the event listener.
 * 
 * @param <E> the event type
 */
public class EventInputStream<E extends Event> {

	private class MyEventHandler extends EventAdapter<E> {

		public boolean onProcess(E event) {
			inEvent = event;
			assert !written;
			written = true;
			return true;
		}
	}

	private final EventListener<E> eventHandler;
	private E inEvent;
	private boolean written;

	/**
	 * Constructs an {@code EventInputStream}.
	 */
	public EventInputStream() {
		eventHandler = new MyEventHandler();
		inEvent = null;
		written = false;
	}

	/**
	 * Returns the event listener to receive events.
	 * 
	 * @return the event listener to receive events
	 */
	public EventListener<E> getEventHandler() {
		return eventHandler;
	}

	/**
	 * Returns the next event.
	 * 
	 * @return the next event
	 */
	public E readEvent() {
		assert written;
		written = false;
		return inEvent;
	}
}
