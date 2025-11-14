package de.gwasch.code.escframework.events.patterns;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.states.states.SimpleState;

/**
 * {@code ControlEventControl} handles control events.
 */
public class ControlEventControl extends PatternEventControl {

	/**
	 * Constructs a {@code ControlEventControl}.
	 * 
	 * @param rule          the {@link Rule} it belongs to
	 * @param typeName      the event control type name
	 * @param consumeEvents indicates if an accepted event becomes consumed, i.e. it
	 *                      shall not be forwarded to further event processors by
	 *                      the serving {@code Distributor}.
	 * @param handler       the event handler
	 */
	public ControlEventControl(Rule rule, String typeName, boolean consumeEvents, RuleEventListener handler) {
		super(rule, typeName, consumeEvents, handler);

	}

	/**
	 * Handles incoming events. It returns false if available the pattern event is
	 * not equal to the incoming event. Otherwise if the event handler accepts the
	 * event it is set as the new current event and it is delegated to the event
	 * handler. Finally, the return value is defined by {@link #consumeEvents()}.
	 */
	public boolean onEvent(Event event) {

		if (getPatternEvent() == null || !getPatternEvent().equals(event)) {
			return false;
		}

		if (getRuleEventListener().accept()) {
			setEvent(event);
			getRuleEventListener().onEvent();
		}

		// NOTE: consumeEvents() must also be considered if event is not processed
		// further.
		return consumeEvents();
	}
}
