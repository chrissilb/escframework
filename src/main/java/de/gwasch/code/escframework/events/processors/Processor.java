package de.gwasch.code.escframework.events.processors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import de.gwasch.code.escframework.events.events.ActivateEvent;
import de.gwasch.code.escframework.events.events.Callback;
import de.gwasch.code.escframework.events.events.CallbackAction;
import de.gwasch.code.escframework.events.events.CancelEvent;
import de.gwasch.code.escframework.events.events.DeactivateEvent;
import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.events.PushAction;
import de.gwasch.code.escframework.events.events.ResumeEvent;
import de.gwasch.code.escframework.events.events.SuspendEvent;
import de.gwasch.code.escframework.events.listeners.CallbackListener;
import de.gwasch.code.escframework.events.listeners.ProcessListener;

//todo, predecessor iterator
//todo, kein "Handler" in Methodennamen

/**
 * {@code Processor} is the main class of all processors. It provides:
 * <ul>
 * <li>Process events by the current processor</li>
 * <li>Forward events to the next processor(s)</li>
 * <li>Handle callback events</li>
 * </ul>
 * It distinguishes between "normal" events processed by the processor network
 * and control events. These five control event types are supported by the
 * framework:
 * <ul>
 * <li>Activate events</li>
 * <li>Deactivate events</li>
 * <li>Suspend events</li>
 * <li>Resume events</li>
 * <li>Cancel events</li>
 * </ul>
 * 
 * @param <E> the event type considered by the {@code Processor}
 */
public abstract class Processor<E extends Event> implements Iterable<Processor<E>> {

	class PredecessorIterator implements Iterator<Processor<E>> {

		private Processor<E> cursor = Processor.this;

		public boolean hasNext() {
			return cursor.predecessor != null;
		}

		public Processor<E> next() {
			cursor = cursor.predecessor;
			return cursor;
		}

	}

	private final static String MULTIPLE_SUCCESSORS_MSG = "Function cannot be used in case of multiple successors. Use function with successorIndex instead.";

	private static int currentId = 0;
	private int id;
	private String name;
	private Processor<E> predecessor;
	private List<Processor<E>> successors;

	private Map<Class<? extends Event>, List<ProcessListener<Event>>> successorsMap;
	private Map<Class<? extends Event>, ProcessListener<Event>> handlerMap;

	/**
	 * Creates a {@code Processor}.
	 * 
	 * @param name its name
	 */
	public Processor(String name) {

		id = currentId++;
		this.name = name;

		predecessor = null;
		successors = new ArrayList<>();

		successorsMap = new HashMap<>();
		handlerMap = new HashMap<>();
	}

	/**
	 * Returns the unique processor ID.
	 * 
	 * @return the unique processor ID.
	 */
	public int getId() {
		return id;
	}

	/**
	 * Returns the processor's name.
	 * 
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the processor's name
	 * 
	 * @param name the name
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Adds a successive processor
	 * 
	 * @param successor a successor
	 */
	public final void addSuccessor(Processor<E> successor) {
		successors.add(successor);
		successor.predecessor = this;

		update(successor);
	}

	private int getSuccessorsCount(Class<?> eventClass) {
		if (successorsMap.get(eventClass) == null) {
			return 0;
		}

		return successorsMap.get(eventClass).size();
	}

	private void addSuccessorHandler(Class<? extends Event> eventClass, ProcessListener<? extends Event> handler) {

		List<ProcessListener<Event>> handlers = successorsMap.get(eventClass);

		if (handlers == null) {
			handlers = new ArrayList<>();
			successorsMap.put(eventClass, handlers);
		}

		handlers.add((ProcessListener<Event>) handler);
	}

	/**
	 * Checks whether a {@link ProcessListener} is installed for the given event class.
	 *
	 * @param <F>        the event type
	 * @param eventClass the event class
	 * @return {@code true} if a listener is installed
	 */
	protected final <F extends Event> boolean hasListener(Class<F> eventClass) {
		ProcessListener<Event> listener = (ProcessListener<Event>) handlerMap.get(eventClass);
		return listener != null;
	}

	/**
	 * Installs a {@link ProcessListener} for the given event class and updates
	 * predecessor successor handler chains.
	 *
	 * @param <F>             the event type
	 * @param eventClass      the event class
	 * @param processListener the listener to install
	 */
	// todo, uninstall geht noch nicht
	protected final <F extends Event> void installListener(Class<F> eventClass,
			ProcessListener<? super F> processListener) {

		handlerMap.put(eventClass, (ProcessListener<Event>) processListener);

		if (predecessor == null) {
			return;
		}

		if (predecessor.getSuccessorsCount(eventClass) == 0) { // add
			for (Processor<E> predecessor : this) {

				if (predecessor.getSuccessorsCount(eventClass) > 0) {
					break;
				}

				predecessor.addSuccessorHandler(eventClass, processListener);
			}
		} else { // update
			int index = predecessor.successors.indexOf(this);
			ProcessListener<?> oldProcessSuccessor = predecessor.successorsMap.get(eventClass).get(index);
			predecessor.successorsMap.get(eventClass).set(index, (ProcessListener<Event>) processListener);
			Processor<E> p = predecessor;

			for (Processor<E> predecessor : predecessor) {

				index = predecessor.successors.indexOf(p);
				ProcessListener<?> handler = predecessor.successorsMap.get(eventClass).get(index);

				if (handler != oldProcessSuccessor) {
					break;
				}

				predecessor.successorsMap.get(eventClass).set(index, (ProcessListener<Event>) processListener);

				p = predecessor;
			}
		}
		// todo, remove
	}

	private void update(Processor<E> successor) {

		for (Class<? extends Event> eventClass : successor.handlerMap.keySet()) {

			ProcessListener<?> processHandler = successor.handlerMap.get(eventClass);

			for (Processor<E> predecessor = successor.predecessor; predecessor != null; predecessor = predecessor.predecessor) {

				predecessor.addSuccessorHandler(eventClass, processHandler);

				if (predecessor.handlerMap.get(eventClass) != null) {
					break;
				}
			}
		}
	}

	/**
	 * Returns the number of direct succeeding processors.
	 *
	 * @return the successor count
	 */
	protected final int getSuccessorCount() {
		return successors.size();
	}

	/**
	 * Processes an event of the specified class and optionally registers a callback listener.
	 *
	 * @param <F>              the event type
	 * @param eventClass       the event class key for handler lookup
	 * @param event            the event to process
	 * @param callbackListener optional callback listener, or {@code null}
	 */
	protected final <F extends Event> void processGeneric(Class<F> eventClass, F event,
			CallbackListener<? super F> callbackListener) {

		if (callbackListener != null) {
			Callback<F> callback = new Callback<>(event, callbackListener);
			event.pushCallback(callback);
		}

		if (handlerMap.get(eventClass) == null) {
			forwardGeneric(eventClass, event);
		} else {
			handlerMap.get(eventClass).process(event);
		}
	}

	/**
	 * Processes an event using its runtime class and registers a callback listener.
	 *
	 * @param <F>              the event type
	 * @param event            the event to process
	 * @param callbackListener optional callback listener, or {@code null}
	 */
	protected final <F extends Event> void processGeneric(F event, CallbackListener<? super F> callbackListener) {
		processGeneric((Class<F>) event.getClass(), event, callbackListener);
	}

	/**
	 * Processes an event of the specified class without a callback listener.
	 *
	 * @param <F>        the event type
	 * @param eventClass the event class key for handler lookup
	 * @param event      the event to process
	 */
	protected final <F extends Event> void processGeneric(Class<F> eventClass, F event) {
		processGeneric(eventClass, event, null);
	}

	/**
	 * Processes an event using its runtime class without a callback listener.
	 *
	 * @param <F>   the event type
	 * @param event the event to process
	 */
	protected final <F extends Event> void processGeneric(F event) {
		processGeneric((Class<F>) event.getClass(), event, null);
	}

	/**
	 * Forwards an event of the specified class to the succeeding processor at
	 * {@code successorIndex} and optionally registers a callback listener.
	 *
	 * @param <F>              the event type
	 * @param successorIndex   the index of the target successor
	 * @param eventClass       the event class key for successor lookup
	 * @param event            the event to forward
	 * @param callbackListener optional callback listener, or {@code null}
	 */
	protected final <F extends Event> void forwardGeneric(int successorIndex, Class<F> eventClass, F event,
			CallbackListener<? super F> callbackListener) {

		if (callbackListener != null) {
			Callback<F> callback = new Callback<>(event, callbackListener);
			event.pushCallback(callback);
		}

		if (successorIndex != 0 && (successorIndex >= successors.size() || successorIndex < 0)) {
			throw new IndexOutOfBoundsException();
		}

		if (getSuccessorsCount(eventClass) == 0) {
			callbackGeneric(event, true);
		} else {
			successorsMap.get(eventClass).get(successorIndex).process(event);
		}
	}

	/**
	 * Forwards an event of the specified class to the single succeeding processor
	 * and optionally registers a callback listener.
	 *
	 * @param <F>              the event type
	 * @param eventClass       the event class key for successor lookup
	 * @param event            the event to forward
	 * @param callbackListener optional callback listener, or {@code null}
	 */
	protected final <F extends Event> void forwardGeneric(Class<F> eventClass, F event,
			CallbackListener<? super F> callbackListener) {

		if (successors.size() > 1) {
			throw new UnsupportedOperationException(MULTIPLE_SUCCESSORS_MSG);
		} else {
			forwardGeneric(0, eventClass, event, callbackListener);
		}
	}

	/**
	 * Forwards an event using its runtime class to the succeeding processor at
	 * {@code successorIndex} with a callback listener.
	 *
	 * @param <F>              the event type
	 * @param successorIndex   the index of the target successor
	 * @param event            the event to forward
	 * @param callbackListener optional callback listener, or {@code null}
	 */
	protected final <F extends Event> void forwardGeneric(int successorIndex, F event,
			CallbackListener<? super F> callbackListener) {
		forwardGeneric(successorIndex, (Class<F>) event.getClass(), event, callbackListener);
	}

	/**
	 * Forwards an event of the specified class to the succeeding processor at
	 * {@code successorIndex} without a callback listener.
	 *
	 * @param <F>            the event type
	 * @param successorIndex the index of the target successor
	 * @param eventClass     the event class key for successor lookup
	 * @param event          the event to forward
	 */
	protected final <F extends Event> void forwardGeneric(int successorIndex, Class<F> eventClass, F event) {
		forwardGeneric(successorIndex, eventClass, event, null);
	}

	/**
	 * Forwards an event using its runtime class to the succeeding processor at
	 * {@code successorIndex} without a callback listener.
	 *
	 * @param <F>            the event type
	 * @param successorIndex the index of the target successor
	 * @param event          the event to forward
	 */
	protected final <F extends Event> void forwardGeneric(int successorIndex, F event) {
		forwardGeneric(successorIndex, (Class<F>) event.getClass(), event, null);
	}

	/**
	 * Forwards an event using its runtime class to the single succeeding processor
	 * with a callback listener.
	 *
	 * @param <F>              the event type
	 * @param event            the event to forward
	 * @param callbackListener optional callback listener, or {@code null}
	 */
	protected final <F extends Event> void forwardGeneric(F event, CallbackListener<? super F> callbackListener) {
		forwardGeneric((Class<F>) event.getClass(), event, callbackListener);
	}

	/**
	 * Forwards an event of the specified class to the single succeeding processor
	 * without a callback listener.
	 *
	 * @param <F>        the event type
	 * @param eventClass the event class key for successor lookup
	 * @param event      the event to forward
	 */
	protected final <F extends Event> void forwardGeneric(Class<F> eventClass, F event) {
		forwardGeneric(eventClass, event, null);
	}

	/**
	 * Forwards an event using its runtime class to the single succeeding processor
	 * without a callback listener.
	 *
	 * @param <F>   the event type
	 * @param event the event to forward
	 */
	protected final <F extends Event> void forwardGeneric(F event) {
		forwardGeneric((Class<F>) event.getClass(), event, null);
	}

	/**
	 * Invokes the next callback on the event's callback stack, optionally executing
	 * it within a {@link PushAction} context.
	 *
	 * @param <F>     the event type
	 * @param event   the event carrying the callback
	 * @param success the processing result
	 * @param context optional push action context for cross-thread callbacks, or {@code null}
	 */
	protected final static <F extends Event> void callbackGeneric(F event, boolean success, PushAction context) {

		if (!event.hasCallback()) {
			return;
		}

		Callback<?> callback = event.popCallback();

		if (context != null) {
			CallbackAction<F> callbackAction = new CallbackAction<F>(callback, success);
			context.setAction(callbackAction);
			context.execute();
		} else {
			callback.callback(success);
		}
	}

	/**
	 * Triggers a callback to the preceding processor.
	 * 
	 * @param <F>     the event type
	 * @param event   the event
	 * @param success indicates if the event processing was successful
	 */
	public final static <F extends Event> void callbackGeneric(F event, boolean success) {
		callbackGeneric(event, success, null);
	}

	/**
	 * Processes normal (non-control) events.
	 * 
	 * @param event            the event
	 * @param callbackListener a callback listener
	 */
	public final void process(E event, CallbackListener<? super E> callbackListener) {
		processGeneric(null, event, callbackListener);
	}

	/**
	 * Processes normal (non-control) events.
	 * 
	 * @param event the event
	 */
	public final void process(E event) {
		processGeneric(null, event);
	}

	/**
	 * Activates the processor network.
	 * 
	 * @param event            an activate event
	 * @param callbackListener a callback listener
	 */
	public final void activate(ActivateEvent event, CallbackListener<ActivateEvent> callbackListener) {
		processGeneric(event, callbackListener);
	}

	/**
	 * Activates the processor network.
	 * 
	 * @param event an activate event
	 */
	public final void activate(ActivateEvent event) {
		processGeneric(event);
	}

	/**
	 * Activates the processor network. Uses a default activate event.
	 * 
	 * @param callbackListener a callback listener
	 */
	public final void activate(CallbackListener<ActivateEvent> callbackListener) {
		processGeneric(new ActivateEvent(), callbackListener);
	}

	/**
	 * Activates the processor network. Uses a default activate event.
	 */
	public final void activate() {
		processGeneric(new ActivateEvent());
	}

	/**
	 * Deactivates the processor network.
	 * 
	 * @param event            a deactivate event
	 * @param callbackListener a callback listener
	 */
	public final void deactivate(DeactivateEvent event, CallbackListener<DeactivateEvent> callbackListener) {
		processGeneric(event, callbackListener);
	}

	/**
	 * Deactivates the processor network.
	 * 
	 * @param event a deactivate event
	 */
	public final void deactivate(DeactivateEvent event) {
		processGeneric(event);
	}

	/**
	 * Deactivates the processor network. Uses a default deactivate event.
	 * 
	 * @param callbackListener a callback listener
	 */
	public final void deactivate(CallbackListener<DeactivateEvent> callbackListener) {
		processGeneric(new DeactivateEvent(), callbackListener);
	}

	/**
	 * Deactivates the processor network. Uses a default deactivate event.
	 */
	public final void deactivate() {
		processGeneric(new DeactivateEvent());
	}

	/**
	 * Suspends the processor network.
	 * 
	 * @param event            a suspend event
	 * @param callbackListener a callback listener
	 */
	public final void suspend(SuspendEvent event, CallbackListener<SuspendEvent> callbackListener) {
		processGeneric(event, callbackListener);
	}

	/**
	 * Suspends the processor network.
	 * 
	 * @param event a suspend event
	 */
	public final void suspend(SuspendEvent event) {
		processGeneric(event);
	}

	/**
	 * Suspends the processor network. Uses a default suspend event.
	 * 
	 * @param callbackListener a callback listener
	 */
	public final void suspend(CallbackListener<SuspendEvent> callbackListener) {
		processGeneric(new SuspendEvent(), callbackListener);
	}

	/**
	 * Suspends the processor network. Uses a default suspend event.
	 */
	public final void suspend() {
		processGeneric(new SuspendEvent());
	}

	/**
	 * Resumes the processor network.
	 * 
	 * @param event            a resume event
	 * @param callbackListener a callback listener
	 */
	public final void resume(ResumeEvent event, CallbackListener<ResumeEvent> callbackListener) {
		processGeneric(event, callbackListener);
	}

	/**
	 * Resumes the processor network.
	 * 
	 * @param event a resume event
	 */
	public final void resume(ResumeEvent event) {
		processGeneric(event);
	}

	/**
	 * Resumes the processor network. Uses a default resume event.
	 * 
	 * @param callbackListener a callback listener
	 */
	public final void resume(CallbackListener<ResumeEvent> callbackListener) {
		processGeneric(new ResumeEvent(), callbackListener);
	}

	/**
	 * Resumes the processor network. Uses a default resume event.
	 */
	public final void resume() {
		processGeneric(new ResumeEvent());
	}

	/**
	 * Cancels the processor network.
	 * 
	 * @param event            a cancel event
	 * @param callbackListener a callback listener
	 */
	public final void cancel(CancelEvent event, CallbackListener<CancelEvent> callbackListener) {
		processGeneric(event, callbackListener);
	}

	/**
	 * Cancels the processor network.
	 * 
	 * @param event a cancel event
	 */
	public final void cancel(CancelEvent event) {
		processGeneric(event);
	}

	/**
	 * Cancels the processor network. Uses a default cancel event.
	 * 
	 * @param callbackListener a callback listener
	 */
	public final void cancel(CallbackListener<CancelEvent> callbackListener) {
		processGeneric(new CancelEvent(), callbackListener);
	}

	/**
	 * Cancels the processor network. Uses a default cancel event.
	 */
	public final void cancel() {
		processGeneric(new CancelEvent());
	}

	/**
	 * Forwards normal (non-control) events.
	 * 
	 * @param event            the event
	 * @param callbackListener a callback listener
	 */
	public final void forward(E event, CallbackListener<? super E> callbackListener) {
		forwardGeneric(null, event, callbackListener);
	}

	/**
	 * Forwards normal (non-control) events.
	 * 
	 * @param event the event
	 */
	public final void forward(E event) {
		forwardGeneric(null, event);
	}

	/**
	 * Forwards normal (non-control) events.
	 * 
	 * @param successorIndex   the index of the succeeding processor
	 * @param event            the event
	 * @param callbackListener a callback listener
	 */
	public final void forward(int successorIndex, E event, CallbackListener<? super E> callbackListener) {
		forwardGeneric(successorIndex, null, event, callbackListener);
	}

	/**
	 * Forwards normal (non-control) events.
	 * 
	 * @param successorIndex the index of the succeeding processor
	 * @param event          the event
	 */
	public final void forward(int successorIndex, E event) {
		forwardGeneric(successorIndex, null, event);
	}

	/**
	 * Forwards an activate event to the succeeding processor.
	 * 
	 * @param event            the activate event
	 * @param callbackListener a callback listener
	 */
	public final void forwardActivate(ActivateEvent event, CallbackListener<ActivateEvent> callbackListener) {
		forwardGeneric(event, callbackListener);
	}

	/**
	 * Forwards an activate event to the succeeding processor.
	 * 
	 * @param event the activate event
	 */
	public final void forwardActivate(ActivateEvent event) {
		forwardGeneric(event);
	}

	/**
	 * Forwards an activate event to a certain succeeding processor.
	 * 
	 * @param successorIndex   the index of the succeeding processor
	 * @param event            the activate event
	 * @param callbackListener a callback listener
	 */
	public final void forwardActivate(int successorIndex, ActivateEvent event,
			CallbackListener<ActivateEvent> callbackListener) {
		forwardGeneric(successorIndex, event, callbackListener);
	}

	/**
	 * Forwards an activate event to a certain succeeding processor.
	 * 
	 * @param successorIndex the index of the succeeding processor
	 * @param event          the activate event
	 */
	public final void forwardActivate(int successorIndex, ActivateEvent event) {
		forwardGeneric(successorIndex, event);
	}

	/**
	 * Forwards a deactivate event to the succeeding processor.
	 * 
	 * @param event            the deactivate event
	 * @param callbackListener a callback listener
	 */
	public final void forwardDeactivate(DeactivateEvent event, CallbackListener<DeactivateEvent> callbackListener) {
		forwardGeneric(event, callbackListener);
	}

	/**
	 * Forwards a deactivate event to the succeeding processor.
	 * 
	 * @param event the deactivate event
	 */
	public final void forwardDeactivate(DeactivateEvent event) {
		forwardGeneric(event);
	}

	/**
	 * Forwards a deactivate event to a certain succeeding processor.
	 * 
	 * @param successorIndex   the index of the succeeding processor
	 * @param event            the deactivate event
	 * @param callbackListener a callback listener
	 */
	public final void forwardDeactivate(int successorIndex, DeactivateEvent event,
			CallbackListener<DeactivateEvent> callbackListener) {
		forwardGeneric(successorIndex, event, callbackListener);
	}

	/**
	 * Forwards an deactivate event to a certain succeeding processor.
	 * 
	 * @param successorIndex the index of the succeeding processor
	 * @param event          the deactivate event
	 */
	public final void forwardDeactivate(int successorIndex, DeactivateEvent event) {
		forwardGeneric(successorIndex, event);
	}

	/**
	 * Forwards a suspend event to the succeeding processor.
	 * 
	 * @param event            the suspend event
	 * @param callbackListener a callback listener
	 */
	public final void forwardSuspend(SuspendEvent event, CallbackListener<SuspendEvent> callbackListener) {
		forwardGeneric(event, callbackListener);
	}

	/**
	 * Forwards a suspend event to the succeeding processor.
	 * 
	 * @param event the suspend event
	 */
	public final void forwardSuspend(SuspendEvent event) {
		forwardGeneric(event);
	}

	/**
	 * Forwards a suspend event to a certain succeeding processor.
	 * 
	 * @param successorIndex   the index of the succeeding processor
	 * @param event            the suspend event
	 * @param callbackListener a callback listener
	 */
	public final void forwardSuspend(int successorIndex, SuspendEvent event,
			CallbackListener<SuspendEvent> callbackListener) {
		forwardGeneric(successorIndex, event, callbackListener);
	}

	/**
	 * Forwards a suspend event to a certain succeeding processor.
	 * 
	 * @param successorIndex the index of the succeeding processor
	 * @param event          the suspend event
	 */
	public final void forwardSuspend(int successorIndex, SuspendEvent event) {
		forwardGeneric(successorIndex, event);
	}

	/**
	 * Forwards a resume event to the succeeding processor.
	 * 
	 * @param event            the resume event
	 * @param callbackListener a callback listener
	 */
	public final void forwardResume(ResumeEvent event, CallbackListener<ResumeEvent> callbackListener) {
		forwardGeneric(event, callbackListener);
	}

	/**
	 * Forwards a resume event to the succeeding processor.
	 * 
	 * @param event the resume event
	 */
	public final void forwardResume(ResumeEvent event) {
		forwardGeneric(event);
	}

	/**
	 * Forwards a resume event to a certain succeeding processor.
	 * 
	 * @param successorIndex   the index of the succeeding processor
	 * @param event            the resume event
	 * @param callbackListener a callback listener
	 */
	public final void forwardResume(int successorIndex, ResumeEvent event,
			CallbackListener<ResumeEvent> callbackListener) {
		forwardGeneric(successorIndex, event, callbackListener);
	}

	/**
	 * Forwards a resume event to a certain succeeding processor.
	 * 
	 * @param successorIndex the index of the succeeding processor
	 * @param event          the resume event
	 */
	public final void forwardResume(int successorIndex, ResumeEvent event) {
		forwardGeneric(successorIndex, event);
	}

	/**
	 * Forwards a cancel event to the succeeding processor.
	 * 
	 * @param event            the cancel event
	 * @param callbackListener a callback listener
	 */
	public final void forwardCancel(CancelEvent event, CallbackListener<CancelEvent> callbackListener) {
		forwardGeneric(event, callbackListener);
	}

	/**
	 * Forwards a cancel event to the succeeding processor.
	 * 
	 * @param event the cancel event
	 */
	public final void forwardCancel(CancelEvent event) {
		forwardGeneric(event);
	}

	/**
	 * Forwards a cancel event to a certain succeeding processor.
	 * 
	 * @param successorIndex   the index of the succeeding processor
	 * @param event            the cancel event
	 * @param callbackListener a callback listener
	 */
	public final void forwardCancel(int successorIndex, CancelEvent event,
			CallbackListener<CancelEvent> callbackListener) {
		forwardGeneric(successorIndex, event, callbackListener);
	}

	/**
	 * Forwards a cancel event to a certain succeeding processor.
	 * 
	 * @param successorIndex the index of the succeeding processor
	 * @param event          the cancel event
	 */
	public final void forwardCancel(int successorIndex, CancelEvent event) {
		forwardGeneric(successorIndex, event);
	}

	// todo, callback-funktion müssten in die listener?

	/**
	 * Triggers a callback for a processed event.
	 *
	 * @param event   the event
	 * @param success the processing result
	 */
	protected final void callback(E event, boolean success) {
		callbackGeneric(event, success);
	}

	/**
	 * Triggers a callback for a processed event within the given {@link PushAction} context.
	 *
	 * @param event   the event
	 * @param success the processing result
	 * @param context the push action context for cross-thread callbacks
	 */
	protected final void callback(E event, boolean success, PushAction context) {
		callbackGeneric(event, success, context);
	}

	/**
	 * Triggers a callback for an activate event.
	 * 
	 * @param event   the event
	 * @param success the result
	 */
	public final void callback(ActivateEvent event, boolean success) {
		callbackGeneric(event, success);
	}

	/**
	 * Triggers a callback for an activate event.
	 * 
	 * @param event   the event
	 * @param success the result
	 * @param context context of the callback
	 */
	public final void callback(ActivateEvent event, boolean success, PushAction context) {
		callbackGeneric(event, success, context);
	}

	/**
	 * Triggers a callback for a deactivate event.
	 * 
	 * @param event   the event
	 * @param success the result
	 */
	public final void callback(DeactivateEvent event, boolean success) {
		callbackGeneric(event, success);
	}

	/**
	 * Triggers a callback for a deactivate event.
	 * 
	 * @param event   the event
	 * @param success the result
	 * @param context context of the callback
	 */
	public final void callback(DeactivateEvent event, boolean success, PushAction context) {
		callbackGeneric(event, success, context);
	}

	/**
	 * Triggers a callback a suspend event.
	 * 
	 * @param event   the event
	 * @param success the result
	 */
	public final void callback(SuspendEvent event, boolean success) {
		callbackGeneric(event, success);
	}

	/**
	 * Triggers a callback a suspend event.
	 * 
	 * @param event   the event
	 * @param success the result
	 * @param context context of the callback
	 */
	public final void callback(SuspendEvent event, boolean success, PushAction context) {
		callbackGeneric(event, success, context);
	}

	/**
	 * Triggers a callback for a resume event.
	 * 
	 * @param event   the event
	 * @param success the result
	 */
	public final void callback(ResumeEvent event, boolean success) {
		callbackGeneric(event, success);
	}

	/**
	 * Triggers a callback for a resume event.
	 * 
	 * @param event   the event
	 * @param success the result
	 * @param context context of the callback
	 */
	public final void callback(ResumeEvent event, boolean success, PushAction context) {
		callbackGeneric(event, success, context);
	}

	/**
	 * Triggers a callback for a cancel event.
	 * 
	 * @param event   the event
	 * @param success the result
	 */
	public final void callback(CancelEvent event, boolean success) {
		callbackGeneric(event, success);
	}

	/**
	 * Triggers a callback for a cancel event. *
	 * 
	 * @param event   the event
	 * @param success the result
	 * @param context context of the callback
	 */
	public final void callback(CancelEvent event, boolean success, PushAction context) {
		callbackGeneric(event, success, context);
	}

	public Iterator<Processor<E>> iterator() {
		return new PredecessorIterator();
	}

	public String toString() {
		return getClass().getSimpleName() + " (" + getName() + ", " + getId() + ')';
	}

	/**
	 * Provides a string which covers handlers and successors of the processor and
	 * of all successive processors.
	 * 
	 * @return a string which covers handlers and successors of the processor and of
	 *         all successive processors
	 */
	public String networkToString() {
		StringBuffer sb = new StringBuffer();
		sb.append("Processors: \n");

		Processor<?> p = this;

		do {
			assert p.getSuccessorCount() <= 1;
			sb.append(" - ");
			sb.append(p);
			sb.append("\n   - Handler: ");

			for (Class<?> eventClass : p.handlerMap.keySet()) {
				String handlerName = p.handlerMap.get(eventClass).toString();
				handlerName = handlerName.substring(46, handlerName.length());
				sb.append(handlerName + ", ");
			}

			sb.append("\n   - Successors: ");

			for (Class<?> eventClass : p.successorsMap.keySet()) {
				assert p.successorsMap.get(eventClass).size() == 1;
				String successorName = p.successorsMap.get(eventClass).get(0).toString();
				successorName = successorName.substring(46, successorName.length());
				sb.append(successorName + ", ");
			}

			sb.append("\n");

			if (p.getSuccessorCount() == 0) {
				break;
			} else {
				p = p.successors.get(0);
			}
		} while (true);

		return sb.toString();
	}
}
