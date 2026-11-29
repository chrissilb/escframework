package de.gwasch.code.escframework.events.processors;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import de.gwasch.code.escframework.events.events.ActivateEvent;
import de.gwasch.code.escframework.events.events.Callback;
import de.gwasch.code.escframework.events.events.CancelEvent;
import de.gwasch.code.escframework.events.events.DeactivateEvent;
import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.events.MainPushAction;
import de.gwasch.code.escframework.events.events.PushAction;
import de.gwasch.code.escframework.events.events.SuspendEvent;
import de.gwasch.code.escframework.events.events.SwingPushAction;
import de.gwasch.code.escframework.events.events.TimerAction;
import de.gwasch.code.escframework.events.listeners.CallbackListener;
import de.gwasch.code.escframework.events.listeners.ProcessListener;
import de.gwasch.code.escframework.utils.logging.Logger;

//todo, deactivate-callback kommt nach dem process-event-callback; suspend/cancel-callback kommt ggf. schon davor. Problem?

/**
 * A {@code ManagedThread} transfers an incoming event to a worker thread.
 * Besides all other standard processors a {@code ManagedThread} is thread-safe.
 * It ensures that predecessor processors contain their {@link Callback}s in
 * their thread via {@link PushAction}. The framework provides
 * {@link MainPushAction} to give feedback to Java's main thread and
 * {@link SwingPushAction} to give feedback to Swing's Event Dispatch Thread
 * (see <a href="https://docs.oracle.com/javase/tutorial/uiswing/">Creating a
 * GUI With Swing</a>).
 * <p>
 * {@code ManagedThread} holds a {@link Condition} to pause its thread. If a
 * {@link TimerAction} becomes processed it calls
 * {@link TimerAction#setCondition(Condition)} and hands over its condition
 * instance. This enables the timer action to pause the thread as well and it
 * enables the managed thread to cancel the pause.
 * 
 * @param <E> the event type considered by the {@code ManagedThread}
 */
public class ManagedThread<E extends Event> extends Processor<E> {

	class CallbackHandler implements CallbackListener<E> {

		public void finish(E event, boolean success) {

			lock.lock();
			try {
				assert Thread.currentThread() == thread;
				assert event == currentEvent;
				Logger.log("finish", ManagedThread.this, event);

				currentEvent = null;
				// todo, ManagedThread sollte selbst erkennen, in welchen Thread zurückgeschickt
				// werden muss
				// das müsste aber immer derselbe sein
				callback(event, success, callbackPushAction.clone());
			} finally {
				lock.unlock();
			}
		}
	}

	class TheThread extends Thread {

		public void run() {

			lock.lock();
			try {
				forwardActivate(activateEvent, new ActivateCallbackHandler());

				while (true) {

					while (currentEvent == null && isActive) {
						try {
							condition.await();
						} catch (InterruptedException e) {
							Thread.currentThread().interrupt();
							throw new RuntimeException(e);
						}
					}

					if (isActive && currentEvent != null) {
						Logger.log("run", ManagedThread.this, currentEvent);
						forward(currentEvent, callbackHandler);
					}

					if (!isActive) {
						assert deactivateCallbackHandler.finishCalled; // todo, kann bei ungünstigem Threadwechsel false
																		// sein. Hier muss auf finishCalled gewartet werden
						callback(deactivateEvent, true, callbackPushAction.clone());
						break;
					}
				}
			} finally {
				lock.unlock();
			}
		}
	}

	class ProcessHandler implements ProcessListener<E> {

		public void process(E event) {

			lock.lock();
			try {
//				assert SwingUtilities.isEventDispatchThread();
				assert currentEvent == null;
//				Logger.log("process", ManagedThread.this, event);

				if (event instanceof TimerAction<?>) {
					TimerAction<?> ta = (TimerAction<?>) event;
					ta.setCondition(condition);
				}

				currentEvent = event;
				condition.signal();
			} finally {
				lock.unlock();
			}
		}
	}

	class ActivateHandler implements ProcessListener<ActivateEvent> {

		public void process(ActivateEvent event) {

			if (thread != null)
				return;

			thread = new TheThread();
			thread.setName(ManagedThread.class.getSimpleName() + lastThreadId++);
			activateEvent = event;
			isActive = true;

			thread.start();
		}
	}

	class ActivateCallbackHandler implements CallbackListener<ActivateEvent> {

		public void finish(ActivateEvent event, boolean success) {

			callback(event, success, callbackPushAction.clone());
		}
	}

	class DeactivateHandler implements ProcessListener<DeactivateEvent> {

		public void process(DeactivateEvent event) {

			deactivateEvent = event;
			deactivateCallbackHandler.finishCalled = false;
			forwardDeactivate(event, deactivateCallbackHandler);

			lock.lock();
			try {
				isActive = false;
				condition.signal();
			} finally {
				lock.unlock();
			}
		}
	}

	class DeactivateCallbackHandler implements CallbackListener<DeactivateEvent> {

		private boolean finishCalled;

		public void finish(DeactivateEvent event, boolean success) {
			finishCalled = true;
		}
	}

	class SuspendHandler implements ProcessListener<SuspendEvent> {

		public void process(SuspendEvent event) {

			forwardSuspend(event);

			lock.lock();
			try {
				if (currentEvent != null) {
					condition.signal();
				}
			} finally {
				lock.unlock();
			}
		}
	}

	class CancelHandler implements ProcessListener<CancelEvent> {

		public void process(CancelEvent event) {

			forwardCancel(event);

			lock.lock();
			try {
				if (currentEvent != null) {
					condition.signal();
				}
			} finally {
				lock.unlock();
			}
		}
	}

	private final ReentrantLock lock = new ReentrantLock();
	private final Condition condition = lock.newCondition();

	private static int lastThreadId = 0;

	private Thread thread;
	private volatile boolean isActive;
	private final PushAction callbackPushAction;

	private volatile E currentEvent;

	private final CallbackListener<E> callbackHandler;
	private final DeactivateCallbackHandler deactivateCallbackHandler;

	private volatile ActivateEvent activateEvent;
	private volatile DeactivateEvent deactivateEvent;

	/**
	 * Constructs a {@code ManagedThread}.
	 * 
	 * @param name               the name of this {@code Processor}
	 * @param callbackPushAction the action to execute a callback action. It is used
	 *                           to deliver the callback in the caller thread.
	 * 
	 * @see MainPushAction
	 * @see SwingPushAction
	 */
	public ManagedThread(String name, PushAction callbackPushAction) {
		super(name);

		thread = null;
		isActive = false;
		this.callbackPushAction = callbackPushAction;

		currentEvent = null;

		callbackHandler = new CallbackHandler();
		deactivateCallbackHandler = new DeactivateCallbackHandler();
		activateEvent = null;
		deactivateEvent = null;

		installListener(null, new ProcessHandler());
		installListener(ActivateEvent.class, new ActivateHandler());
		installListener(DeactivateEvent.class, new DeactivateHandler());
		installListener(SuspendEvent.class, new SuspendHandler());
		installListener(CancelEvent.class, new CancelHandler());
	}

	/**
	 * Constructs a {@code ManagedThread}. The name of this {@code Processor} is an
	 * empty {@code String}.
	 * 
	 * @param callbackPushAction the action to execute a callback action. It is used
	 *                           to deliver the callback in the caller thread.
	 * 
	 * @see MainPushAction
	 * @see SwingPushAction
	 */
	public ManagedThread(PushAction callbackPushAction) {
		this("", callbackPushAction);
	}
}
