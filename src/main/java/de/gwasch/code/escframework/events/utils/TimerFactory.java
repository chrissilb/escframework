package de.gwasch.code.escframework.events.utils;

import java.util.PriorityQueue;
import java.util.concurrent.BlockingQueue;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.events.MainPushAction;
import de.gwasch.code.escframework.events.events.PushAction;
import de.gwasch.code.escframework.events.events.SwingPushAction;
import de.gwasch.code.escframework.events.events.TimerAction;
import de.gwasch.code.escframework.events.processors.Dispatcher;
import de.gwasch.code.escframework.events.processors.Executor;
import de.gwasch.code.escframework.events.processors.ManagedThread;
import de.gwasch.code.escframework.events.processors.Scheduler;

/**
 * The {@code TimerFactory} enables to build a processor network to handle
 * {@link TimerAction}s. They are used to trigger time-dependent events.
 */
public class TimerFactory {

	private TimerFactory() {
	}

	/**
	 * Creates a timer processor network.
	 * @param <E> the event type of the processor network
	 * @param callbackPushAction the push action which gives feedback in the client thread
	 * @return the first processor of the processor network
	 */
	public static <E extends Event> Dispatcher<TimerAction<E>> createTimer(PushAction callbackPushAction) {

		Dispatcher<TimerAction<E>> eventDispatcher;

		new PNBuilder<TimerAction<E>>("timer").add(eventDispatcher = new Dispatcher<>())
//			.add(new Initializer<>())
				.add(new Scheduler<>(new PriorityQueue<>(), true)).add(new ManagedThread<>(callbackPushAction))
				.add(new Executor<>());

		return eventDispatcher;
	}

	/**
	 * Creates a timer processor network using a {@link SwingPushAction}.
	 * @param <E> the event type of the processor network
	 * @return the first processor of the processor network
	 */
	public static <E extends Event> Dispatcher<TimerAction<E>> createSwingTimer() {
		SwingPushAction spa = new SwingPushAction();
		return createTimer(spa);
	}

	/**
	 * Creates a timer processor network using a {@link MainPushAction}.
	 * @param <E> the event type of the processor network
	 * @param queue BlockingQueue to transfer an action to the main thread
	 * @return the first processor of the processor network
	 */
	public static <E extends Event> Dispatcher<TimerAction<E>> createMainTimer(BlockingQueue<Runnable> queue) {
		MainPushAction mpa = new MainPushAction(queue);
		return createTimer(mpa);
	}
}
