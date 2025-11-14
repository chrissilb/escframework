package de.gwasch.code.escframework.events.listeners;

import de.gwasch.code.escframework.events.events.Callback;
import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.processors.Processor;

/**
 * Collects {@code Callbacks} of multiple successor {@code Processors} and
 * OR-links {@code success}. This class can be used by event processors with
 * multiple successive processors.
 * 
 * @param <E> the event type considered by the {@code MergeCallbackHandler}
 * 
 * @see Processor
 * @see Callback
 */
public class MergeCallbackHandler<E extends Event> implements CallbackListener<E> {

	private int nrRemainingCallbacks;
	private boolean success;
	private E callbackEvent;

	/**
	 * Creates a {@code MergeCallbackHandler}.
	 * 
	 * @param nrCallbacks   number of expected callbacks which is equal to the
	 *                      number of successive processors.
	 * @param callbackEvent the callback event which is triggered after all
	 *                      callbacks of successors received
	 */
	public MergeCallbackHandler(int nrCallbacks, E callbackEvent) {
		assert nrCallbacks > 0;
		nrRemainingCallbacks = nrCallbacks;
		success = true;
		this.callbackEvent = callbackEvent;
	}

	/**
	 * Returns the number of remaining callbacks.
	 * 
	 * @return the number of remaining callbacks
	 */
	public int getNrRemainingCallbacks() {
		return nrRemainingCallbacks;
	}

	/**
	 * Provides a callback after all successors gave feedback. The {@code success}
	 * is OR-linked of all feedbacks.
	 */
	public void finish(E event, boolean success) {

		nrRemainingCallbacks--;
		assert nrRemainingCallbacks >= 0;

		this.success |= success;

		if (nrRemainingCallbacks == 0) {
			Processor.callbackGeneric(callbackEvent, this.success);
		}
	}

}
