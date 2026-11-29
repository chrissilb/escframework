package de.gwasch.code.escframework.events.events;

import java.util.ArrayList;
import java.util.List;

/**
 * {@code TransAction} tries to execute a list of actions as a transaction. That
 * means if one of the actions fails, i.e. {@code execute()} returns
 * {@code false}, the actions delivered via {@code getUndoAction()} of all
 * actions which got already executed become executed in the opposite order.
 */
public class TransAction extends AbstractAction {

	/**
	 * Ordered list of actions executed as a transaction.
	 */
	private List<Action> actions;

	/**
	 * Creates a {@code TransAction}.
	 */
	public TransAction() {
		actions = new ArrayList<>();
	}

	/**
	 * Adds an action.
	 * 
	 * @param action an action to add
	 */
	public void addAction(Action action) {
		actions.add(action);
	}

	/**
	 * Tries to execute all actions. if one of the actions fails, i.e.
	 * {@code execute()} returns {@code false}, the actions delivered via
	 * {@code getUndoAction()} of all actions which got already executed become
	 * executed in the opposite order.
	 * 
	 * @return {@code true} if all actions could be executed successfully; otherwise
	 *         {@code false}.
	 */
	public boolean execute() {

		for (int i = 0; i < actions.size(); i++) {

			if (!actions.get(i).execute()) {

				for (; i >= 0; i--) {
					Action undo = actions.get(i).getUndoAction();
					if (undo != null) {
						undo.execute();
					}
				}

				return false;
			}
		}

		return true;
	}
}