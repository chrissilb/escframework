package de.gwasch.code.escframework.events.listeners;

import de.gwasch.code.escframework.events.events.Event;

/**
 * A {@code PostEventListener} provides common finalizing functionality for an
 * {@link EventListener}. Classes which use event listeners can offer to set
 * post event listeners to parameterize the behavior.
 */
public interface PostEventListener {

	/**
	 * Foreseen to be called at the end of {@link EventListener#onProcess(Event)}.
	 * 
	 * @param source      the source for possible feedback
	 * @param event       the event
	 * @param consumed    indicates if the event was consumed by the event listener,
	 *                    i.e. shall not be forwarded to further processors
	 * @param returnValue the return value of the event listener
	 * @param throwable   a throwable triggered by the event listener
	 * @return if the event shall be forwarded to further processors
	 */
	boolean onProcess(Object source, Event event, boolean consumed, Object returnValue, Throwable throwable);
}
