package de.gwasch.code.escframework.events.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * {@code ParallelAction} executes a list of child {@link Action}s concurrently
 * and succeeds only if all child actions complete with {@code true} without
 * cancellation.
 *
 * @see SequenceAction
 */
public class ParallelAction extends AbstractAction {

	private static final long serialVersionUID = 1L;

	/**
	 * List of child actions executed in parallel.
	 */
	private final List<Action> actions;
	/**
	 * Flag indicating whether execution of this parallel action has been cancelled.
	 */
	private volatile boolean cancelled;

	/**
	 * Constructs an empty {@code ParallelAction}.
	 */
	public ParallelAction() {
		this.actions = new ArrayList<>();
	}

	/**
	 * Constructs a {@code ParallelAction} initialized with the given actions.
	 *
	 * @param actions the child actions to execute concurrently
	 */
	public ParallelAction(List<Action> actions) {
		this.actions = new ArrayList<>(actions);
	}

	/**
	 * Adds a child action to be executed concurrently.
	 *
	 * @param action the action to add
	 */
	public void addAction(Action action) {
		actions.add(action);
	}

	/**
	 * Returns an unmodifiable view of the child actions.
	 *
	 * @return the child actions
	 */
	public List<Action> getActions() {
		return Collections.unmodifiableList(actions);
	}

	/**
	 * Executes all child actions concurrently using daemon worker threads and
	 * waits for all of them to finish.
	 *
	 * @return {@code true} if all child actions returned {@code true} and execution was not cancelled
	 */
	@Override
	public boolean execute() {
		cancelled = false;
		if (actions.isEmpty()) {
			return true;
		}

		ExecutorService pool = Executors.newFixedThreadPool(actions.size(), r -> {
			Thread t = new Thread(r, "ParallelAction-worker");
			t.setDaemon(true);
			return t;
		});

		try {
			List<Future<Boolean>> futures = new ArrayList<>(actions.size());
			for (Action action : actions) {
				futures.add(pool.submit(action::execute));
			}

			boolean allSucceeded = true;
			for (Future<Boolean> future : futures) {
				if (!Boolean.TRUE.equals(future.get())) {
					allSucceeded = false;
				}
			}
			return allSucceeded && !cancelled;
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		} catch (ExecutionException e) {
			throw new RuntimeException(e.getCause());
		} finally {
			pool.shutdownNow();
		}
	}

	@Override
	public void cancel() {
		cancelled = true;
		for (Action action : actions) {
			action.cancel();
		}
	}

	@Override
	public void suspend() {
		for (Action action : actions) {
			action.suspend();
		}
	}

	@Override
	public void resume() {
		for (Action action : actions) {
			action.resume();
		}
	}

	/**
	 * Returns a {@code ParallelAction} containing all non-null undo actions of
	 * the child actions, or {@code null} if none provide an undo action.
	 *
	 * @return the composite undo action, or {@code null}
	 */
	@Override
	public Action getUndoAction() {
		List<Action> undos = new ArrayList<>();
		for (Action action : actions) {
			Action undo = action.getUndoAction();
			if (undo != null) {
				undos.add(undo);
			}
		}
		return undos.isEmpty() ? null : new ParallelAction(undos);
	}
}
