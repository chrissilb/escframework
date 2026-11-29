package de.gwasch.code.escframework.events.events;

import java.util.concurrent.locks.Condition;

import de.gwasch.code.escframework.events.utils.TimerFactory;

//NOTE: TimerAction does not directly react on cancel. This is because cancelled Actions can be reused, 
// e.g. for reenqueuing after suppressed in a Scheduler. In this case execute() will be called again.
//todo, timer action sollte immer wiederverwendet werden
/**
 * A {@code TimerAction} carries an event which has a push time in the future.
 * It pauses the current thread until its push time. Usually this happens in the
 * timer processor network.
 * 
 * @see TimerFactory
 * @param <E> the type of the child events
 */
public class TimerAction<E extends Event> extends AbstractAction {

	/**
	 * Condition used to await or cancel the timer delay.
	 */
	private Condition condition;
	/**
	 * The target event scheduled for its push time.
	 */
	private final E event;

	/**
	 * Creates a {@code TimerAction}.
	 * 
	 * @param event the event which shall be triggered at its push time
	 */
	public TimerAction(E event) {
		this.event = event;
		condition = null;
	}
//	
//	public Condition getCondition() {
//		return condition;
//	}

	/**
	 * Sets a condition to pause the current thread. Thus, the object which provides
	 * the condition is able to cancel the pause. Usually it is called by
	 * {@code ManagedThread}.
	 * 
	 * @param condition the condition
	 */
	public void setCondition(Condition condition) {
		this.condition = condition;
	}

	/**
	 * Returns the event which shall be triggered at its push time.
	 * 
	 * @return the event
	 */
	public E getEvent() {
		return event;
	}

	public boolean execute() {

		long timeout = (event.getPushTime() - System.currentTimeMillis()) * 1000000L;

		if (timeout > 0L) {
			try {
				// todo, awaitNanos ist nicht mehr nötig
				timeout = condition.awaitNanos(timeout);
			} catch (InterruptedException e) {
				throw new RuntimeException(e);
			}
		}

		if (timeout > 0) {
			return false;
		}
//		else if (isCancelled) {
//			return false;
//		}

		return true;
	}

	public void suspend() {
		event.suspend();
	}

	public void resume() {
		event.resume();
	}

	// todo, anpassen für suspended
	public int compareTo(Event evt) {
//		System.out.println("    compareTo:" + this + " to " + cmp);

//		if (isCancelled) {
//			throw new IllegalStateException("Event is cancelled. PushTime is unknown.");
//		}

		@SuppressWarnings("unchecked")
		TimerAction<E> cmp = (TimerAction<E>) evt;

		long diff = event.getPushTime() - cmp.event.getPushTime();
		if (diff > 0L) {
			return 1;
		} else if (diff < 0L) {
			return -1;
		} else {
			return 0;
		}
	}

	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof TimerAction<?> cmp)) {
			return false;
		}
		return event == cmp.event;
	}

	public int hashCode() {
		return System.identityHashCode(event);
	}

	public String toString() {
		StringBuffer sb = new StringBuffer();
		sb.append(super.toString());
		sb.append(": ");
		sb.append(event.toString());
		return sb.toString();
	}
}