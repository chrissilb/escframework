package de.gwasch.code.escframework.events.events;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * {@code LoopAction} repeatedly executes a child {@link Action} at a
 * configurable interval, optionally bounded by a maximum number of iterations
 * and/or a maximum total duration.
 *
 * @see SequenceAction
 */
public class LoopAction extends AbstractAction {

	private static final long serialVersionUID = 1L;

	/**
	 * The child action executed in each loop iteration.
	 */
	private final Action action;
	/**
	 * Pause interval in milliseconds between iterations.
	 */
	private final long intervalMs;
	/**
	 * Maximum number of iterations, or {@code <= 0} for no iteration limit.
	 */
	private final int maxIterations;
	/**
	 * Maximum execution duration in milliseconds, or {@code <= 0} for no duration limit.
	 */
	private final long maxDurationMs;
	/**
	 * Flag indicating whether the loop has been cancelled.
	 */
	private volatile boolean cancelled;
	/**
	 * Flag indicating whether the loop is currently suspended.
	 */
	private volatile boolean suspended;
	/**
	 * Number of child executions that completed successfully during the last run.
	 */
	private int executedIterations;

	/**
	 * Constructs a {@code LoopAction} bounded by iteration count and/or duration.
	 *
	 * @param action        the child action to execute cyclically
	 * @param intervalMs    pause between iterations in milliseconds ({@code 0} for no pause)
	 * @param maxIterations maximum number of iterations ({@code <= 0} for unlimited)
	 * @param maxDurationMs maximum total duration in milliseconds ({@code <= 0} for unlimited)
	 */
	public LoopAction(Action action, long intervalMs, int maxIterations, long maxDurationMs) {
		this.action = Objects.requireNonNull(action, "action must not be null");
		this.intervalMs = Math.max(0L, intervalMs);
		this.maxIterations = maxIterations;
		this.maxDurationMs = maxDurationMs;
	}

	/**
	 * Constructs a {@code LoopAction} bounded only by iteration count.
	 *
	 * @param action        the child action to execute cyclically
	 * @param intervalMs    pause between iterations in milliseconds ({@code 0} for no pause)
	 * @param maxIterations maximum number of iterations ({@code <= 0} for unlimited)
	 */
	public LoopAction(Action action, long intervalMs, int maxIterations) {
		this(action, intervalMs, maxIterations, 0L);
	}

	/**
	 * Returns the child action executed on each iteration.
	 *
	 * @return the child action
	 */
	public Action getAction() {
		return action;
	}

	/**
	 * Returns the pause interval between iterations in milliseconds.
	 *
	 * @return the interval in milliseconds
	 */
	public long getIntervalMs() {
		return intervalMs;
	}

	/**
	 * Returns the configured maximum iteration count.
	 *
	 * @return the maximum iteration count, or {@code <= 0} if unlimited
	 */
	public int getMaxIterations() {
		return maxIterations;
	}

	/**
	 * Returns the configured maximum duration in milliseconds.
	 *
	 * @return the maximum duration in milliseconds, or {@code <= 0} if unlimited
	 */
	public long getMaxDurationMs() {
		return maxDurationMs;
	}

	/**
	 * Returns the number of child iterations completed during the last execution.
	 *
	 * @return the number of completed iterations
	 */
	public int getExecutedIterations() {
		return executedIterations;
	}

	/**
	 * Executes the child action cyclically until the configured bounds are
	 * reached, the child returns {@code false}, or the loop is cancelled.
	 *
	 * @return {@code true} if the loop completed its bounds normally; {@code false}
	 *         if cancelled, interrupted, or a child execution returned {@code false}
	 */
	@Override
	public boolean execute() {
		cancelled = false;
		executedIterations = 0;
		long startTime = System.currentTimeMillis();

		try {
			while (true) {
				if (cancelled || Thread.currentThread().isInterrupted()) {
					return false;
				}
				if (maxIterations > 0 && executedIterations >= maxIterations) {
					return true;
				}
				if (maxDurationMs > 0 && (System.currentTimeMillis() - startTime) >= maxDurationMs) {
					return true;
				}

				synchronized (this) {
					while (suspended && !cancelled) {
						wait();
					}
				}
				if (cancelled) {
					return false;
				}

				if (!action.execute()) {
					return false;
				}
				executedIterations++;

				if (cancelled) {
					return false;
				}
				if (maxIterations > 0 && executedIterations >= maxIterations) {
					return true;
				}
				if (maxDurationMs > 0 && (System.currentTimeMillis() - startTime) >= maxDurationMs) {
					return true;
				}

				if (intervalMs > 0) {
					long waitMs = intervalMs;
					if (maxDurationMs > 0) {
						long remaining = startTime + maxDurationMs - System.currentTimeMillis();
						if (remaining <= 0) {
							return true;
						}
						waitMs = Math.min(intervalMs, remaining);
					}
					synchronized (this) {
						if (!cancelled) {
							wait(waitMs);
						}
					}
				}
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			return false;
		}
	}

	@Override
	public synchronized void cancel() {
		cancelled = true;
		action.cancel();
		notifyAll();
	}

	@Override
	public synchronized void suspend() {
		suspended = true;
		action.suspend();
	}

	@Override
	public synchronized void resume() {
		suspended = false;
		action.resume();
		notifyAll();
	}

	/**
	 * Returns a {@link SequenceAction} containing one undo action per completed
	 * iteration, or {@code null} if no iteration ran or the child has no undo action.
	 *
	 * @return the composite undo action, or {@code null}
	 */
	@Override
	public Action getUndoAction() {
		if (executedIterations <= 0) {
			return null;
		}
		Action singleUndo = action.getUndoAction();
		if (singleUndo == null) {
			return null;
		}
		List<Action> undos = new ArrayList<>(executedIterations);
		for (int i = 0; i < executedIterations; i++) {
			Action undo = action.getUndoAction();
			if (undo != null) {
				undos.add(undo);
			}
		}
		return undos.isEmpty() ? null : new SequenceAction(undos);
	}
}
