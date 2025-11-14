package de.gwasch.code.escframework.events.patterns;

/**
 * {@code RuleEventListener} is the rule-specific event listener for an
 * {@code PatternEventControl}.
 */
public interface RuleEventListener {
	/**
	 * This method becomes triggered on incoming events from the event control. The
	 * current event can be retrieved from {@link PatternEventControl#getEvent()}.
	 */
	void onEvent();

	/**
	 * This method indicates if an incoming event is accepted. It is especially
	 * foreseen to ignore events in certain {@code RuleMode}s. If this method
	 * returns false both functionality to process an incoming event by the
	 * PatternEventControl is prevented and {@link #onEvent()} becomes not invoked.
	 * 
	 * @return if the incoming event is accepted or not
	 */
	boolean accept();
}
