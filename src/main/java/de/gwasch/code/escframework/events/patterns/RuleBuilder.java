package de.gwasch.code.escframework.events.patterns;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.states.states.State;

/**
 * {@code RuleBuilder} can be used to parameterize a {@code Rule}. It follows
 * the Builder Design Pattern. In {@link Rule} more extensive documentation on
 * parameters can be found.
 */
public class RuleBuilder {

	private Rule rule;

	/**
	 * Creates a {@code RuleBuilder}.
	 * 
	 * @param rule the rule to parameterize
	 */
	public RuleBuilder(Rule rule) {
		this.rule = rule;
	}

	/**
	 * Creates a {@code RuleBuilder} for {@link GeneralRule}.
	 */
	public RuleBuilder() {
		this(new GeneralRule());
	}

	/**
	 * Returns the parameterized rule.
	 * 
	 * @return the parameterized rule
	 */
	public Rule toRule() {
		return rule;
	}

	/**
	 * Invokes {@link Rule#setName(String)}.
	 * 
	 * @param name see basis
	 * @return {@code this}
	 */
	public RuleBuilder name(String name) {
		rule.setName(name);
		return this;
	}

	/**
	 * Invokes {@link Rule#setTriggerInterval(int)}.
	 * 
	 * @param triggerInterval see basis
	 * @return {@code this}
	 */
	public RuleBuilder triggerInterval(int triggerInterval) {
		rule.setTriggerInterval(triggerInterval);
		return this;
	}

	/**
	 * Invokes {@link Rule#setMaxTriggerDeviationFactor(double)}.
	 * 
	 * @param maxTriggerDeviationFactor see basis
	 * @return {@code this}
	 */
	public RuleBuilder maxTriggerDeviationFactor(double maxTriggerDeviationFactor) {
		rule.setMaxTriggerDeviationFactor(maxTriggerDeviationFactor);
		return this;
	}

	/**
	 * Invokes {@link Rule#setMaxTriggerCount(int)}.
	 * 
	 * @param maxTriggerCount see basis
	 * @return {@code this}
	 */
	public RuleBuilder maxTriggerCount(int maxTriggerCount) {
		rule.setMaxTriggerCount(maxTriggerCount);
		return this;
	}

	/**
	 * Invokes {@link Rule#setRangeCondition(RangeCondition)}.
	 * 
	 * @param rangeCondition see basis
	 * @return {@code this}
	 */
	public RuleBuilder rangeCondition(RangeCondition rangeCondition) {
		rule.setRangeCondition(rangeCondition);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEvent(Event)} for event type
	 * "trigger"
	 * 
	 * @param triggerPatternEvent see basis
	 * @return {@code this}
	 */
	public RuleBuilder triggerPatternEvent(Event triggerPatternEvent) {
		rule.getPatternEventControl("trigger").setPatternEvent(triggerPatternEvent);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setConsumeEvents(boolean)} for event type
	 * "trigger"
	 * 
	 * @param consumeTriggerEvents see basis
	 * 
	 * @return {@code this}
	 */
	public RuleBuilder consumeTriggerEvents(boolean consumeTriggerEvents) {
		rule.getPatternEventControl("trigger").setConsumeEvents(consumeTriggerEvents);
		return this;
	}

	/**
	 * Invokes {@link TriggerEventControl#setEventHistory(EventHistory)} for event
	 * type "trigger"
	 * 
	 * @param eventHistory see basis
	 * @return {@code this}
	 */
	public RuleBuilder eventHistory(EventHistory eventHistory) {
		((TriggerEventControl) rule.getPatternEventControl("trigger")).setEventHistory(eventHistory);
		return this;
	}

	/**
	 * Invokes {@link Rule#setImplicitFirstTrigger(boolean)}.
	 * 
	 * @param implicitFirstTrigger see basis
	 * @return {@code this}
	 */
	public RuleBuilder implicitFirstTrigger(boolean implicitFirstTrigger) {
		rule.setImplicitFirstTrigger(implicitFirstTrigger);
		return this;
	}

	/**
	 * Invokes {@link Rule#setActionEventState(State)}.
	 * 
	 * @param actionEventState see basis
	 * @return {@code this}
	 */
	public RuleBuilder actionEventState(State<Event> actionEventState) {
		rule.setActionEventState(actionEventState);
		return this;
	}

	/**
	 * Invokes {@link Rule#setActionEvent(Event)}.
	 * 
	 * @param actionEvent see basis
	 * @return {@code this}
	 */
	public RuleBuilder actionEvent(Event actionEvent) {
		rule.setActionEvent(actionEvent);
		return this;
	}

	/**
	 * Invokes {@link Rule#setActionFinishEvent(Event)}.
	 * 
	 * @param actionFinishEvent see basis
	 * @return {@code this}
	 */
	public RuleBuilder actionFinishEvent(Event actionFinishEvent) {
		rule.setActionFinishEvent(actionFinishEvent);
		return this;
	}

	/**
	 * Invokes {@link Rule#setActionInterval(int)}.
	 * 
	 * @param actionInterval see basis
	 * @return {@code this}
	 */
	public RuleBuilder actionInterval(int actionInterval) {
		rule.setActionInterval(actionInterval);
		return this;
	}

	/**
	 * Invokes {@link Rule#setMaxActionDeviationFactor(double)}.
	 * 
	 * @param maxActionDeviationFactor see basis
	 * @return {@code this}
	 */
	public RuleBuilder maxActionDeviationFactor(double maxActionDeviationFactor) {
		rule.setMaxActionDeviationFactor(maxActionDeviationFactor);
		return this;
	}

	/**
	 * Invokes {@link Rule#setActionCount(int)}.
	 * 
	 * @param maxActionCount see basis
	 * @return {@code this}
	 */
	public RuleBuilder maxActionCount(int maxActionCount) {
		rule.setMaxActionCount(maxActionCount);
		return this;
	}

	/**
	 * Invokes {@link Rule#setFirstActionImmediately(boolean)}.
	 * 
	 * @param firstActionImmediately see basis
	 * @return {@code this}
	 */
	public RuleBuilder firstActionImmediately(boolean firstActionImmediately) {
		rule.setFirstActionImmediately(firstActionImmediately);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEventState(State)} for event
	 * type "activate"
	 * 
	 * @param activatePatternEventState see basis
	 * @return {@code this}
	 */
	public RuleBuilder activatePatternEventState(State<Event> activatePatternEventState) {
		rule.getPatternEventControl("activate").setPatternEventState(activatePatternEventState);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEvent(Event)} for event type
	 * "activate"
	 * 
	 * @param activatePatternEvent see basis
	 * 
	 * @return {@code this}
	 */
	public RuleBuilder activatePatternEvent(Event activatePatternEvent) {
		rule.getPatternEventControl("activate").setPatternEvent(activatePatternEvent);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setConsumeEvents(boolean)} for event type
	 * "activate"
	 * 
	 * @param consumeActivateEvents see basis
	 * @return {@code this}
	 */
	public RuleBuilder consumeActivateEvents(boolean consumeActivateEvents) {
		rule.getPatternEventControl("activate").setConsumeEvents(consumeActivateEvents);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEventState(State)} for event
	 * type "deactivate"
	 * 
	 * @param deactivatePatternEventState see basis
	 * @return {@code this}
	 */
	public RuleBuilder deactivatePatternEventState(State<Event> deactivatePatternEventState) {
		rule.getPatternEventControl("deactivate").setPatternEventState(deactivatePatternEventState);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEvent(Event)} for event type
	 * "deactivate"
	 * 
	 * @param deactivatePatternEvent see basis
	 * @return {@code this}
	 */
	public RuleBuilder deactivatePatternEvent(Event deactivatePatternEvent) {
		rule.getPatternEventControl("deactivate").setPatternEvent(deactivatePatternEvent);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setConsumeEvents(boolean)} for event type
	 * "deactivate"
	 * 
	 * @param consumeDeactivateEvents see basis
	 * @return {@code this}
	 */
	public RuleBuilder consumeDeactivateEvents(boolean consumeDeactivateEvents) {
		rule.getPatternEventControl("deactivate").setConsumeEvents(consumeDeactivateEvents);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEventState(State)} for event
	 * type "suspend"
	 * 
	 * @param suspendPatternEventState see basis
	 * @return {@code this}
	 */
	public RuleBuilder suspendPatternEventState(State<Event> suspendPatternEventState) {
		rule.getPatternEventControl("suspend").setPatternEventState(suspendPatternEventState);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEvent(Event)} for event type
	 * "suspend"
	 * 
	 * @param suspendPatternEvent see basis
	 * @return {@code this}
	 */
	public RuleBuilder suspendPatternEvent(Event suspendPatternEvent) {
		rule.getPatternEventControl("suspend").setPatternEvent(suspendPatternEvent);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setConsumeEvents(boolean)} for event type
	 * "suspend"
	 * 
	 * @param consumeSuspendEvents see basis
	 * @return {@code this}
	 */
	public RuleBuilder consumeSuspendEvents(boolean consumeSuspendEvents) {
		rule.getPatternEventControl("suspend").setConsumeEvents(consumeSuspendEvents);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEventState(State)} for event
	 * type "resume"
	 * 
	 * @param resumePatternEventState see basis
	 * @return {@code this}
	 */
	public RuleBuilder resumePatternEventState(State<Event> resumePatternEventState) {
		rule.getPatternEventControl("resume").setPatternEventState(resumePatternEventState);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setPatternEvent(Event)} for event type
	 * "resume"
	 * 
	 * @param resumePatternEvent see basis
	 * @return {@code this}
	 */
	public RuleBuilder resumePatternEvent(Event resumePatternEvent) {
		rule.getPatternEventControl("resume").setPatternEvent(resumePatternEvent);
		return this;
	}

	/**
	 * Invokes {@link PatternEventControl#setConsumeEvents(boolean)} for event type
	 * "resume"
	 * 
	 * @param consumeResumeEvents see basis
	 * @return {@code this}
	 */
	public RuleBuilder consumeResumeEvents(boolean consumeResumeEvents) {
		rule.getPatternEventControl("resume").setConsumeEvents(consumeResumeEvents);
		return this;
	}
}
