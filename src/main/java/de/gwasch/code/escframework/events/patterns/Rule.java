package de.gwasch.code.escframework.events.patterns;

import java.util.ArrayList;
import java.util.List;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.states.states.SimpleState;
import de.gwasch.code.escframework.states.states.State;

/**
 * A {@code Rule} is the main entity of a {@link PatternMatcher}. It contains a
 * group of incoming event patterns and further conditions. Based on this it
 * creates outgoing events.
 */
public abstract class Rule {

	private PatternMatcher patternMatcher;

	private String name;
	private SimpleState<RuleMode> ruleMode;
	private List<EventControl> eventControls; // todo, controlEvents mit gleichem Typ sind möglich

	private int triggerInterval; // Zeitraum in dem Trigger-Events in einer Range gesammelt werden
	private double maxTriggerDeviationFactor;
	private int maxTriggerCount; // Größe der Range
	private RangeCondition rangeCondition;
	private boolean implicitFirstTrigger;

	private State<Event> actionEvent;
	private Event actionFinishEvent;
	private int actionInterval; // Zeitraum nachdem ein Action-Event ausgelöst wird
	private double maxActionDeviationFactor;
	private int maxActionCount; // Anzahl von Action-Events
	private boolean firstActionImmediately;

	private TriggerIntervalEvent triggerIntervalEvent;
	private ActionIntervalEvent actionIntervalEvent;

	private int actionCount;
	private Event lastEvent;

	/**
	 * Creates a new Rule.
	 */
	public Rule() {
		name = null;
		ruleMode = new SimpleState<>(RuleMode.class, "ruleMode");
		ruleMode.setValue(RuleMode.INACTIVE);

		eventControls = new ArrayList<>();

		triggerInterval = 0;
		maxTriggerDeviationFactor = 0.0;
		maxTriggerCount = -1;
		rangeCondition = RangeCondition.ONCE_EQ;
		implicitFirstTrigger = false;

		actionEvent = new SimpleState<>(Event.class, "actionEvent");
		actionFinishEvent = null;
		actionInterval = 0;
		maxActionDeviationFactor = 0.0;
		maxActionCount = -1;
		firstActionImmediately = false;

		triggerIntervalEvent = null;
		actionIntervalEvent = null;

		actionCount = 0;
		lastEvent = null;
	}

	/**
	 * Returns the corresponding pattern matcher.
	 * 
	 * @return the corresponding pattern matcher
	 */
	protected PatternMatcher getPatternMatcher() {
		return patternMatcher;
	}

	void setPatternMatcher(PatternMatcher patternMatcher) {
		this.patternMatcher = patternMatcher;
	}

	/**
	 * Registers a {@link PatternEventControl} with this rule.
	 *
	 * @param patternEventControl the pattern event control to add
	 */
	protected void addPatternEventControl(PatternEventControl patternEventControl) {
		eventControls.add(patternEventControl);
	}

	/**
	 * Returns a pattern event control of the rule by its type name
	 * @param typeName the name of the event control type
	 * @return the pattern event control or {@code null} if not found
	 */
	public PatternEventControl getPatternEventControl(String typeName) {
		for (EventControl ec : eventControls) {
			if (ec.getTypeName().equals(typeName)) {
				return (PatternEventControl) ec;
			}
		}

		return null;
	}

	/**
	 * Unregisters an {@link EventControl} from this rule.
	 *
	 * @param controlEvent the event control to remove
	 */
	protected void removeEventControl(EventControl controlEvent) {
		eventControls.remove(controlEvent);
	}

	/**
	 * Returns all {@link EventControl} instances registered with this rule.
	 *
	 * @return the list of registered event controls
	 */
	protected List<EventControl> getEventControls() {
		return eventControls;
	}

	/**
	 * Returns the rule name.
	 * 
	 * @return the rule name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets a rule name.
	 * 
	 * @param name a rule name
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Returns the rule mode state.
	 * 
	 * @return the rule mode state
	 */
	public SimpleState<RuleMode> getRuleModeState() {
		return ruleMode;
	}

	/**
	 * Returns the rule mode.
	 * 
	 * @return the rule mode
	 */
	public RuleMode getRuleMode() {
		return ruleMode.getValue();
	}

	/**
	 * Sets a rule mode.
	 * 
	 * @param ruleMode the new rule mode
	 */
	public void setRuleMode(RuleMode ruleMode) {
		this.ruleMode.setValue(ruleMode);
	}

	/**
	 * Returns a time interval within trigger events are collected in a
	 * {@link Range}.
	 * 
	 * @return the trigger interval in ms
	 */
	public int getTriggerInterval() {
		return triggerInterval;
	}

	// todo, auf änderung reagieren
	/**
	 * Sets the trigger interval within trigger events are collected in a
	 * {@link Range}.
	 * 
	 * @param interval the trigger interval in ms
	 */
	public void setTriggerInterval(int interval) {
		this.triggerInterval = interval;
	}

	/**
	 * Returns a maximum deviation factor of the trigger interval so that it can
	 * vary randomly.
	 * 
	 * @return the maximum deviation factor
	 */
	public double getMaxTriggerDeviationFactor() {
		return maxTriggerDeviationFactor;
	}

	/**
	 * Sets the maximum deviation factor of the trigger interval so that it can vary
	 * randomly. 0 means no deviation.
	 * 
	 * @param maxTriggerDeviationFactor the maximum deviation factor
	 */
	public void setMaxTriggerDeviationFactor(double maxTriggerDeviationFactor) {
		this.maxTriggerDeviationFactor = maxTriggerDeviationFactor;
	}

	/**
	 * Returns the maximum amount of collected trigger events in a {@link Range}.
	 * 
	 * @return the maximum amount of trigger events
	 */
	public int getMaxTriggerCount() {
		return maxTriggerCount;
	}

	/**
	 * Sets the maximum amount of collected trigger events in a {@link Range}.
	 * 
	 * @param maxTriggerCount the maximum amount of trigger events
	 */
	public void setMaxTriggerCount(int maxTriggerCount) {
		this.maxTriggerCount = maxTriggerCount;
	}

	/**
	 * Returns the {@link RangeCondition} for trigger events.
	 * 
	 * @return the range condition
	 */
	public RangeCondition getRangeCondition() {
		return rangeCondition;
	}

	/**
	 * Sets the {@link RangeCondition} for trigger events.
	 * 
	 * @param rangeCondition the range condition
	 */
	public void setRangeCondition(RangeCondition rangeCondition) {
		this.rangeCondition = rangeCondition;
	}

	/**
	 * Returns if an implicit first trigger event is assumed during activation of
	 * the rule.
	 * 
	 * @return if an implicit first trigger event is assumed
	 */
	public boolean implicitFirstTrigger() {
		return implicitFirstTrigger;
	}

	/**
	 * Sets if an implicit first trigger event is assumed during activation of the
	 * rule.
	 * 
	 * @param implicitFirstTrigger if an implicit first trigger event is assumed
	 */
	public void setImplicitFirstTrigger(boolean implicitFirstTrigger) {
		this.implicitFirstTrigger = implicitFirstTrigger;
	}

	/**
	 * Returns the action event state.
	 * 
	 * @return the action event state
	 */
	public State<Event> getActionEventState() {
		return actionEvent;
	}

	/**
	 * Sets the action event encapsulated by a state.
	 * 
	 * @param actionEventState the action event state
	 */

	public void setActionEventState(State<Event> actionEventState) {
		actionEvent = actionEventState;
	}

	/**
	 * Returns the action event.
	 * 
	 * @return the action event
	 */
	public Event getActionEvent() {
		return actionEvent.getValue();
	}

	/**
	 * Sets the action event.
	 * 
	 * @param actionEvent the action event.
	 */
	public void setActionEvent(Event actionEvent) {
		assert actionEvent.getPushTime() == 0; // NOTE: cannot be delayed because of InvocationStack.push()
		this.actionEvent.setValue(actionEvent);
	}

	/**
	 * Returns an event pattern indicating that the triggered action is finished.
	 * 
	 * @return the action finish event pattern
	 */
	public Event getActionFinishEvent() {
		return actionFinishEvent;
	}

	/**
	 * Sets an event pattern indicating that the triggered action is finished.
	 * 
	 * @param actionFinishEvent the action finish event pattern
	 */
	public void setActionFinishEvent(Event actionFinishEvent) {
		this.actionFinishEvent = actionFinishEvent;
	}

	/**
	 * Returns the time interval after an action event shall be triggered.
	 * 
	 * @return the time interval in ms
	 */
	public int getActionInterval() {
		return actionInterval;
	}

	/**
	 * Sets a time interval after an action event shall be triggered.
	 * 
	 * @param actionInterval the time interval in ms
	 */
	public void setActionInterval(int actionInterval) {
		this.actionInterval = actionInterval;
	}

	/**
	 * Returns a maximum deviation factor of the action interval so that it can vary
	 * randomly.
	 * 
	 * @return the maximum deviation factor
	 */
	public double getMaxActionDeviationFactor() {
		return maxActionDeviationFactor;
	}

	/**
	 * Sets the maximum deviation factor of the action interval so that it can vary
	 * randomly. 0 means no deviation.
	 * 
	 * @param maxActionDeviationFactor the maximum deviation factor
	 */
	public void setMaxActionDeviationFactor(double maxActionDeviationFactor) {
		this.maxActionDeviationFactor = maxActionDeviationFactor;
	}

	/**
	 * Returns the maximum amount of action events.
	 * 
	 * @return the maximum amount of action events
	 */
	public int getMaxActionCount() {
		return maxActionCount;
	}

	/**
	 * Sets the maximum amount of action events.
	 * 
	 * @param maxActionCount the maximum amount of action events
	 */
	public void setMaxActionCount(int maxActionCount) {
		this.maxActionCount = maxActionCount;
	}

	/**
	 * Returns if the first action event is triggered immediately.
	 * 
	 * @return if the first action event is triggered immediately
	 */
	public boolean firstActionImmediately() {
		return firstActionImmediately;
	}

	/**
	 * Sets if the first action event is triggered immediately.
	 * 
	 * @param firstActionImmediately if the first action event is triggered
	 *                               immediately
	 */
	public void setFirstActionImmediately(boolean firstActionImmediately) {
		this.firstActionImmediately = firstActionImmediately;
	}

	/**
	 * Returns the trigger interval event. Once it is received the range of trigger
	 * event becomes evaluated.
	 * 
	 * @return the trigger interval event
	 */
	public TriggerIntervalEvent getTriggerIntervalEvent() {
		return triggerIntervalEvent;
	}

	/**
	 * Returns the trigger interval event. Once it is received the range of trigger
	 * event becomes evaluated.
	 * 
	 * @param triggerIntervalEvent the trigger interval event
	 */
	public void setTriggerIntervalEvent(TriggerIntervalEvent triggerIntervalEvent) {
		this.triggerIntervalEvent = triggerIntervalEvent;
	}

	/**
	 * Returns the action interval event. Once it is received an action event might be triggered.
	 * @return the action interval event
	 */
	public ActionIntervalEvent getActionIntervalEvent() {
		return actionIntervalEvent;
	}

	/**
	 * Sets an action interval event. Once it is received an action event might be triggered.
	 * @param actionIntervalEvent the action interval event
	 */
	public void setActionIntervalEvent(ActionIntervalEvent actionIntervalEvent) {
		this.actionIntervalEvent = actionIntervalEvent;
	}

	/**
	 * Returns the number of triggered action events.
	 * @return the number of triggered action events
	 */
	public int getActionCount() {
		return actionCount;
	}

	/**
	 * Increments the count of triggered action events by one.
	 */
	protected void incrementActionCount() {
		this.actionCount++;
	}

	/**
	 * Sets the count of triggered action events.
	 *
	 * @param actionCount the new action count
	 */
	protected void setActionCount(int actionCount) {
		this.actionCount = actionCount;
	}

	/**
	 * Returns the last event which was received.
	 * @return the last event which was received
	 */
	public Event getLastEvent() {
		return lastEvent;
	}

	/**
	 * Sets the last event which was received.
	 * @param lastEvent the last event which was received
	 */
	public void setLastEvent(Event lastEvent) {
		this.lastEvent = lastEvent;
	}

	/**
	 * Dummy handler for trigger interval events
	 */
	public void onTriggerIntervalEvent() {
	}

	/**
	 * Dummy handler for action interval events
	 */
	public void onActionIntervalEvent() {
	}

	/**
	 * Dummy handler for action finish events
	 */
	public void onActionFinishEvent() {
	}

	public String toString() {
		return name;
	}
}
