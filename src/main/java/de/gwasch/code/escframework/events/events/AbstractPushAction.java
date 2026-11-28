package de.gwasch.code.escframework.events.events;

/**
 * {@code AbstractPushAction} is the default super class of a {@code PushAction}.
 * 
 */
public abstract class AbstractPushAction extends AbstractAction implements PushAction {

	private static final long serialVersionUID = 1L;
	
	private Action action;
	
	protected AbstractPushAction() {
		this(null);
	}
	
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
