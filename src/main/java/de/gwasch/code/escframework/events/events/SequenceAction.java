package de.gwasch.code.escframework.events.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * {@code SequenceAction} executes a list of child {@link Action}s strictly in
 * sequence. If any child action fails or the sequence is cancelled, execution
 * stops immediately and returns {@code false}.
 *
 * @see ParallelAction
 * @see TransAction
 */
public class SequenceAction extends AbstractAction {

	private static final long serialVersionUID = 1L;

	/**
	 * Ordered list of child actions executed sequentially.
	 */
	private final List<Action> actions;
	/**
	 * Flag indicating whether execution of this sequence has been cancelled.
	 */
	private volatile boolean cancelled;
	/**
	 * Currently executing child action, or {@code null} when idle.
	 */
	private transient volatile Action currentAction;

	/**
	 * Constructs an empty {@code SequenceAction}.
	 */
	public SequenceAction() {
		this.actions = new ArrayList<>();
	}

	/**
	 * Constructs a {@code SequenceAction} initialized with the given actions.
	 *
	 * @param actions the child actions to execute in order
	 */
	public SequenceAction(List<Action> actions) {
		this.actions = new ArrayList<>(actions);
	}

	/**
	 * Appends a child action to this sequence.
	 *
	 * @param action the action to append
	 */
	public void addAction(Action action) {
		actions.add(action);
	}

	/**
	 * Returns an unmodifiable view of the child actions in this sequence.
	 *
	 * @return the child actions
	 */
	public List<Action> getActions() {
		return Collections.unmodifiableList(actions);
	}

	/**
	 * Executes all child actions in sequence until all succeed, one fails, or
	 * the sequence is cancelled.
	 *
	 * @return {@code true} if all child actions succeeded without cancellation
	 */
	@Override
	public boolean execute() {
		cancelled = false;
		currentAction = null;

		for (Action action : actions) {
			if (cancelled || Thread.currentThread().isInterrupted()) {
				return false;
			}
			currentAction = action;
			try {
				if (!action.execute() || cancelled) {
					return false;
				}
			} finally {
				currentAction = null;
			}
		}

		return true;
	}

	@Override
	public void cancel() {
		cancelled = true;
		Action active = currentAction;
		if (active != null) {
			active.cancel();
		}
	}

	@Override
	public void suspend() {
		Action active = currentAction;
		if (active != null) {
			active.suspend();
		}
	}

	@Override
	public void resume() {
		Action active = currentAction;
		if (active != null) {
			active.resume();
		}
	}

	/**
	 * Returns a {@code SequenceAction} executing all non-null undo actions of
	 * the child actions in reverse order, or {@code null} if no child provides
	 * an undo action.
	 *
	 * @return the composite undo action, or {@code null}
	 */
	@Override
	public Action getUndoAction() {
		List<Action> undos = new ArrayList<>();
		for (int i = actions.size() - 1; i >= 0; i--) {
			Action undo = actions.get(i).getUndoAction();
			if (undo != null) {
				undos.add(undo);
			}
		}
		return undos.isEmpty() ? null : new SequenceAction(undos);
	}
}
