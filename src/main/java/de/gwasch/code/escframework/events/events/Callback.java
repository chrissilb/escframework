package de.gwasch.code.escframework.events.events;

import de.gwasch.code.escframework.events.listeners.CallbackListener;
import de.gwasch.code.escframework.events.processors.Processor;

/**
 * A gives feedback to a {@link Processor}.
 * @param <E> the {@code Event} type
 */
public final class Callback<E extends Event> {

	private E event;
	private CallbackListener<? super E> callbackListener;
	
	/**
	 * Creates a {@code Callback}.
	 * @param event the processed event
	 * @param callbackListener the callback listener
	 */
	public Callback(E event, CallbackListener<? super E> callbackListener) {
		this.event = event;
		this.callbackListener = callbackListener;
	}

	/**
	 * Informs the callback listener.
	 * @param success {@code true} if event processing was successful; otherwise {@code false}
	 */
	public void callback(boolean success) {
		callbackListener.finish(event, success);
	}
}
