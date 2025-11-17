package de.gwasch.code.escframework.events.patterns;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.states.states.SimpleState;

/**
 * {@code TriggerEventControl} handles trigger events.
 */
public class TriggerEventControl extends PatternEventControl {

	private int lastEventId;
	private EventHistory eventHistory; // todo, evtl entfernen, indem man bei activate und deactivate nur neue events
										// akzeptiert

	private Range range;
	private boolean distributeEvents;

	/**
	 * Constructs a {@code TriggerEventControl}.
	 * 
	 * @param rule          the {@link Rule} it belongs to
	 * @param typeName      the event control type name
	 * @param consumeEvents indicates if an accepted event becomes consumed, i.e. it
	 *                      shall not be forwarded to further event processors by
	 *                      the serving {@code Distributor}.
	 * @param handler       the event handler
	 */
	public TriggerEventControl(Rule rule, String typeName, boolean consumeEvents, RuleEventListener handler) {
		super(rule, typeName, consumeEvents, handler);

		lastEventId = -1;
		eventHistory = EventHistory.EVERY;

		range = null;
		distributeEvents = false;
	}

	/**
	 * Returns the event history.
	 * 
	 * @return the event history
	 */
	public EventHistory getEventHistory() {
		return eventHistory;
	}

	/**
	 * Sets the event history.
	 * 
	 * @param eventHistory the event history
	 */
	public void setEventHistory(EventHistory eventHistory) {
		this.eventHistory = eventHistory;
	}

	/**
	 * Returns the {@code Range} for trigger events.
	 * 
	 * @return the {@code Range}
	 */
	public Range getRange() {
		return range;
	}

	/**
	 * Sets the {@code Range} for trigger events.
	 * 
	 * @param range the {@code Range}
	 */
	public void setRange(Range range) {
		this.range = range;
	}

	/**
	 * Returns if events shall be distributed to the {@code RuleEventListener}.
	 * 
	 * @return if an events shall be distributed
	 */
	public boolean doEventsDistribute() {
		return distributeEvents;
	}

	/**
	 * Sets if events shall be distributed to the {@code RuleEventListener}.
	 * 
	 * @param doDistribute if they shall be distributed
	 */
	public void setEventDistribution(boolean doDistribute) {
		distributeEvents = doDistribute;
	}

	// todo, muss consumeEvents() beim return nicht immer berücksichtigt werden so
	// wie in ControlEventControl?
	/**
	 * Handles incoming events. It returns false if the event handler does not
	 * accept the event or if available the pattern event is not equal to the
	 * incoming event. Otherwise it returns false if the event does not fulfill the
	 * expectations of the event history. This is the case if the event is new but
	 * {@code REINSERTED} is expected or if the event is not new but {@code NEW} is
	 * expected. If the expectations are fulfilled the event is added to the range
	 * if available and if the event distribution is set the event is set as the new
	 * current event and it is delegated to the event handler. Finally, the return
	 * value is defined by {@link #consumeEvents()}.
	 */
	public boolean onEvent(Event event) {

		if (!getRuleEventListener().accept() || getPatternEvent() == null || !getPatternEvent().equals(event)) {
			return false;
		}

		if (eventHistory != EventHistory.EVERY) {
			boolean isNewEvent = event.getId() > lastEventId;

			if (isNewEvent) {
				lastEventId = event.getId();
				if (eventHistory == EventHistory.REINSERTED) {
					return false;
				}
			} else {
				if (eventHistory == EventHistory.NEW) {
					return false;
				}
			}
		}

		if (range != null) {
			range.add(event);
		}
		if (distributeEvents) {
			setEvent(event);
			getRuleEventListener().onEvent();
		}

		return consumeEvents();
	}
}
