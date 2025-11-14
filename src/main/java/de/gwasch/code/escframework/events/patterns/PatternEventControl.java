package de.gwasch.code.escframework.events.patterns;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.states.states.SimpleState;
import de.gwasch.code.escframework.states.states.State;

/**
 * The {@code PatternEventControl} handles incoming events based on a pattern
 * event. Incoming events which are equal to the pattern event are foreseen to
 * processed.
 */
public abstract class PatternEventControl implements EventControl {

	private Rule rule;
	private State<Event> patternEvent;
	private boolean consumeEvents;
	private SimpleState<Event> event;
	private RuleEventListener handler;

	/**
	 * Constructs a {@code PatternEventControl}. It creates a {@link SimpleState} as
	 * a pattern event state.
	 * 
	 * @param rule          the {@link Rule} it belongs to
	 * @param typeName      the event control type name
	 * @param consumeEvents indicates if an accepted event becomes consumed, i.e. it
	 *                      shall not be forwarded to further event processors by
	 *                      the serving {@code Distributor}.
	 * @param handler       the event handler
	 */
	protected PatternEventControl(Rule rule, String typeName, boolean consumeEvents, RuleEventListener handler) {
		this.rule = rule;
		patternEvent = new SimpleState<>(Event.class, typeName + "Pattern");
		this.consumeEvents = consumeEvents;
		event = new SimpleState<>(Event.class, typeName);
		this.handler = handler;
	}

	/**
	 * Returns the rule it belongs to.
	 * 
	 * @return the rule
	 */
	public Rule getRule() {
		return rule;
	}

	public String getTypeName() {
		return getEventState().getName();
	}

	/**
	 * Returns the pattern event state.
	 * 
	 * @return the pattern event state
	 */
	public State<Event> getPatternEventState() {
		return patternEvent;
	}

	/**
	 * Sets the pattern event state.
	 * 
	 * @param patternEventState the pattern event state
	 */
	public void setPatternEventState(State<Event> patternEventState) {
		patternEvent = patternEventState;
	}

	/**
	 * Returns the pattern event.
	 * 
	 * @return the pattern event.
	 */
	public Event getPatternEvent() {
		return patternEvent.getValue();
	}

	/**
	 * Sets the pattern event.
	 * 
	 * @param patternEvent the pattern event
	 */
	public void setPatternEvent(Event patternEvent) {
		this.patternEvent.setValue(patternEvent);
	}

	/**
	 * Indicates if the incoming event was consumed, i.e. it shall not be forwarded
	 * to further event processors by the serving {@code Distributor}.
	 * 
	 * @return if the incoming event was consumed
	 */
	public boolean consumeEvents() {
		return consumeEvents;
	}

	/**
	 * Indicates if incoming event shall be consumed.
	 * 
	 * @param consumeEvents in incoming event shall be consumed
	 */
	public void setConsumeEvents(boolean consumeEvents) {
		this.consumeEvents = consumeEvents;
	}

	/**
	 * Returns the event state for the current event.
	 * 
	 * @return the event state
	 */
	public SimpleState<Event> getEventState() {
		return event;
	}

	/**
	 * Returns the current event.
	 * 
	 * @return the current event.
	 */
	public Event getEvent() {
		return event.getValue();
	}

	/**
	 * Sets the current event.
	 * 
	 * @param event the current event
	 */
	public void setEvent(Event event) {
		getRule().setLastEvent(event);
		this.event.setValue(event);
	}

	/**
	 * Returns the {@code RuleEventListener} which is used to delegate incoming
	 * events if they are accepted by the event control.
	 * 
	 * @return the {@code RuleEventListener}
	 */
	public RuleEventListener getRuleEventListener() {
		return handler;
	}

	public String toString() {
		return patternEvent.toString();
	}
}