package de.gwasch.code.escframework.events.listeners;

import de.gwasch.code.escframework.events.events.ActivateEvent;
import de.gwasch.code.escframework.events.events.CancelEvent;
import de.gwasch.code.escframework.events.events.DeactivateEvent;
import de.gwasch.code.escframework.events.events.ResumeEvent;
import de.gwasch.code.escframework.events.events.SuspendEvent;
import de.gwasch.code.escframework.events.processors.Dispatcher;

/**
 * The {@code StateListener} allows to register for state transitions of a
 * processor network at the {@link Dispatcher}.
 * 
 * @see Dispatcher
 * @see StateAdapter
 */
public interface StateListener {

	/**
	 * An {@link ActivateEvent} occurred.
	 */
	void onActivate();

	/**
	 * An {@link ActivateEvent} got finished.
	 * 
	 * @param success if activation was successful
	 */
	void onActivated(boolean success);

	/**
	 * A {@link DeactivateEvent} occurred.
	 */
	void onDeactivate();

	/**
	 * A {@link DeactivateEvent} got finished.
	 * 
	 * @param success if deactivation was successful
	 */
	void onDeactivated(boolean success);

	/**
	 * A {@link SuspendEvent} occurred.
	 */
	void onSuspend();

	/**
	 * An {@link SuspendEvent} got finished.
	 * 
	 * @param success if suspension was successful
	 */
	void onSuspended(boolean success);

	/**
	 * A {@link ResumeEvent} occurred.
	 */
	void onResume();

	/**
	 * A {@link ResumeEvent} got finished.
	 * 
	 * @param success if resumption was successful
	 */
	void onResumed(boolean success);

	/**
	 * A {@link CancelEvent} occurred.
	 */
	void onCancel();

	/**
	 * A {@link CancelEvent} got finished.
	 * 
	 * @param success if cancellation was successful
	 */
	void onCancelled(boolean success);

	/**
	 * A normal event got occurred after none of it was active.
	 */
	void onWorking();

	/**
	 * A normal event got finished and now none of it is active anymore.
	 */
	void onIdle();
}