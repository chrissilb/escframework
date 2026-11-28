package de.gwasch.code.escframework.events.events;

/**
 * {@code AbstractPushAction} is the default super class of a {@code PushAction}.
 * 
 */
public abstract class AbstractPushAction extends AbstractAction implements PushAction {

	private static final long serialVersionUID = 1L;
	
	/**
	 * The action carried by this push action.
	 */
	private Action action;
	
	/**
	 * Constructs an empty {@code AbstractPushAction} without an initial action.
	 */
	protected AbstractPushAction() {
		this(null);
	}
	
	/**
	 * Constructs an {@code AbstractPushAction} wrapping the given {@link Action}.
	 *
	 * @param action the action to wrap
	 */
	protected AbstractPushAction(Action action) {
		this.action = action;
	}
	
	public abstract AbstractPushAction clone();
	
	public Action getAction() {
		return action;
	}

	public void setAction(Action action) {
		this.action = action;
	}
	
	public String toString() {
		
		StringBuffer sb = new StringBuffer();
		sb.append(super.toString());
		sb.append(": ");
		sb.append(action);
		
		return sb.toString();
	}
}
