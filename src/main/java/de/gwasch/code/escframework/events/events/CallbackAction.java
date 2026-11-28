package de.gwasch.code.escframework.events.events;

import de.gwasch.code.escframework.events.processors.ManagedThread;

/**
 * A callback action encapsulates a {@link Callback} and its result. This is
 * needed for processor backward communication if the preceding processor
 * transfers evens from one thread to another thread, e.g. {@link ManagedThread}.
 * 
 * @param <E> the event type
 */
public class CallbackAction<E extends Event> extends AbstractAction {

	/**
	 * The callback to invoke upon execution.
	 */
	private Callback<?> callback;
	/**
	 * The success flag passed to the callback.
	 */
	private boolean success;

	/**
	 * Creates a {@code CallbackAction}.
	 * @param callback the callback
	 * @param success the processing result
	 */
	public CallbackAction(Callback<?> callback, boolean success) {
		this.callback = callback;
		this.success = success;
	}

	/**
	 * Triggers the callback.
	 */
	public boolean execute() {
		callback.callback(success);
		return true;
	}
}