package de.gwasch.code.escframework.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import de.gwasch.code.escframework.events.events.AbstractAction;
import de.gwasch.code.escframework.events.events.AbstractEvent;
import de.gwasch.code.escframework.events.events.Action;
import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.events.LoopAction;
import de.gwasch.code.escframework.events.events.MainPushAction;
import de.gwasch.code.escframework.events.events.ParallelAction;
import de.gwasch.code.escframework.events.events.SequenceAction;
import de.gwasch.code.escframework.events.events.TimerAction;
import de.gwasch.code.escframework.events.events.TransAction;
import de.gwasch.code.escframework.events.listeners.EventAdapter;
import de.gwasch.code.escframework.events.listeners.StateAdapter;
import de.gwasch.code.escframework.events.patterns.PatternMatcher;
import de.gwasch.code.escframework.events.patterns.RangeCondition;
import de.gwasch.code.escframework.events.patterns.Rule;
import de.gwasch.code.escframework.events.patterns.RuleBuilder;
import de.gwasch.code.escframework.events.processors.Dispatcher;
import de.gwasch.code.escframework.events.processors.Executor;
import de.gwasch.code.escframework.events.processors.Initializer;
import de.gwasch.code.escframework.events.processors.ManagedThread;
import de.gwasch.code.escframework.events.processors.Processor;
import de.gwasch.code.escframework.events.processors.Scheduler;
import de.gwasch.code.escframework.events.utils.PNBuilder;

class EventFrameworkTest {

	private static class TestEvent extends AbstractEvent {
		private static final long serialVersionUID = 1L;
		private final String tag;

		TestEvent(String tag) {
			this.tag = tag;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj) {
				return true;
			}
			if (!(obj instanceof TestEvent other)) {
				return false;
			}
			return tag.equals(other.tag);
		}

		@Override
		public int hashCode() {
			return tag.hashCode();
		}
	}

	private static class RecordingAction extends AbstractAction {
		private static final long serialVersionUID = 1L;
		private final String name;
		private final boolean succeed;
		private final List<String> log;

		RecordingAction(String name, boolean succeed, List<String> log) {
			this.name = name;
			this.succeed = succeed;
			this.log = log;
		}

		@Override
		public boolean execute() {
			log.add("exec:" + name);
			return succeed;
		}

		@Override
		public Action getUndoAction() {
			return new AbstractAction() {
				private static final long serialVersionUID = 1L;

				@Override
				public boolean execute() {
					log.add("undo:" + name);
					return true;
				}
			};
		}
	}

	@Test
	void processorNetworkExecutesAndDispatchesActions() {
		Dispatcher<Action> dispatcher = new Dispatcher<>("disp");
		Processor<Action> top = new PNBuilder<Action>("net")
				.add(new Scheduler<>())
				.add(dispatcher)
				.add(new Executor<>())
				.top();

		List<String> events = new ArrayList<>();
		dispatcher.register(RecordingAction.class, new EventAdapter<>() {
			@Override
			public boolean onProcess(RecordingAction event) {
				events.add("onProcess:" + event.name);
				return true;
			}

			@Override
			public void onFinish(RecordingAction event, boolean success) {
				events.add("onFinish:" + event.name + ":" + success);
			}
		});

		top.activate();
		top.process(new RecordingAction("a1", true, events));
		top.deactivate();

		assertEquals(List.of("onProcess:a1", "exec:a1", "onFinish:a1:true"), events);
	}

	@Test
	void dispatcherHandlesReentrantEventsWithoutCorruptingListenerLists() {
		Dispatcher<TestEvent> dispatcher = new Dispatcher<>("reentrantDisp");
		Processor<TestEvent> top = new PNBuilder<TestEvent>("reentrant")
				.add(dispatcher)
				.top();

		List<String> l1Calls = new ArrayList<>();
		List<String> l2Calls = new ArrayList<>();
		AtomicBoolean firedInner = new AtomicBoolean(false);

		dispatcher.register(TestEvent.class, new EventAdapter<>() {
			@Override
			public boolean onProcess(TestEvent event) {
				l1Calls.add("proc:" + event.tag);
				if ("outer".equals(event.tag) && firedInner.compareAndSet(false, true)) {
					top.process(new TestEvent("inner"));
				}
				return true;
			}

			@Override
			public void onFinish(TestEvent event, boolean success) {
				l1Calls.add("fin:" + event.tag);
			}
		});

		dispatcher.register(TestEvent.class, new EventAdapter<>() {
			@Override
			public boolean onProcess(TestEvent event) {
				l2Calls.add("proc:" + event.tag);
				return true;
			}

			@Override
			public void onFinish(TestEvent event, boolean success) {
				l2Calls.add("fin:" + event.tag);
			}
		});

		top.activate();
		top.process(new TestEvent("outer"));

		assertEquals(List.of("proc:outer", "proc:inner", "fin:inner", "fin:outer"), l1Calls);
		assertEquals(List.of("proc:inner", "fin:inner", "proc:outer", "fin:outer"), l2Calls);
	}

	@Test
	void transActionCommitsAndRollsBackViaUndoActions() {
		List<String> successLog = new ArrayList<>();
		TransAction okTx = new TransAction();
		okTx.addAction(new RecordingAction("s1", true, successLog));
		okTx.addAction(new RecordingAction("s2", true, successLog));
		assertTrue(okTx.execute());
		assertEquals(List.of("exec:s1", "exec:s2"), successLog);

		List<String> rollbackLog = new ArrayList<>();
		TransAction failTx = new TransAction();
		failTx.addAction(new RecordingAction("f1", true, rollbackLog));
		failTx.addAction(new RecordingAction("f2", false, rollbackLog));
		assertFalse(failTx.execute());
		assertEquals(List.of("exec:f1", "exec:f2", "undo:f2", "undo:f1"), rollbackLog);
	}

	@Test
	void patternMatcherFiresActionAfterMatchingRuleThreshold() {
		Dispatcher<Event> inDisp = new Dispatcher<>("inDisp");
		Processor<Event> inPn = new PNBuilder<Event>("in")
				.add(new Initializer<>())
				.add(inDisp)
				.top();

		Dispatcher<Event> outDisp = new Dispatcher<>("outDisp");
		Processor<Event> outPn = new PNBuilder<Event>("out").add(outDisp).top();

		inPn.activate();
		outPn.activate();

		TestEvent activateEvt = new TestEvent("activate");
		TestEvent triggerEvt = new TestEvent("trigger");
		TestEvent actionEvt = new TestEvent("action");

		List<String> firedActions = new ArrayList<>();
		outDisp.register(TestEvent.class, new EventAdapter<>() {
			@Override
			public boolean onProcess(TestEvent event) {
				firedActions.add(event.tag);
				return true;
			}
		});

		PatternMatcher matcher = new PatternMatcher(inDisp, outPn);
		Rule rule = new RuleBuilder()
				.name("twoTriggersRule")
				.activatePatternEvent(activateEvt)
				.triggerPatternEvent(triggerEvt)
				.triggerInterval(5000)
				.rangeCondition(RangeCondition.ONCE_MT)
				.maxTriggerCount(1)
				.actionEvent(actionEvt)
				.toRule();
		matcher.addRule(rule);

		inPn.process(new TestEvent("activate"));
		inPn.process(new TestEvent("trigger"));
		assertTrue(firedActions.isEmpty());

		inPn.process(new TestEvent("trigger"));
		assertEquals(List.of("action"), firedActions);

		matcher.removeRule(rule);
		inPn.process(new TestEvent("activate"));
		inPn.process(new TestEvent("trigger"));
		inPn.process(new TestEvent("trigger"));
		assertEquals(List.of("action"), firedActions);
	}

	@Test
	void transActionRollbackHandlesNullUndoActionsSafely() {
		TransAction tx = new TransAction();
		tx.addAction(new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean execute() {
				return true;
			}
		});
		tx.addAction(new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean execute() {
				return false;
			}
		});

		assertFalse(tx.execute());
	}

	@Test
	void timerActionEqualsAndHashCodeHandleNullAndForeignTypes() {
		TestEvent event = new TestEvent("t");
		TimerAction<TestEvent> ta1 = new TimerAction<>(event);
		TimerAction<TestEvent> ta2 = new TimerAction<>(event);

		assertTrue(ta1.equals(ta1));
		assertTrue(ta1.equals(ta2));
		assertFalse(ta1.equals(null));
		assertFalse(ta1.equals("not-a-timer-action"));
		assertEquals(ta1.hashCode(), ta2.hashCode());
	}

	@Test
	void managedThreadProcessesActionsAndDeactivatesCleanly() throws InterruptedException {
		BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();
		Dispatcher<Action> disp = new Dispatcher<>("mtDisp");
		Processor<Action> top = new PNBuilder<Action>("mt")
				.add(disp)
				.add(new ManagedThread<>(new MainPushAction(queue)))
				.add(new Executor<>())
				.top();

		CountDownLatch activated = new CountDownLatch(1);
		CountDownLatch finished = new CountDownLatch(1);
		CountDownLatch deactivated = new CountDownLatch(1);
		List<String> log = new ArrayList<>();

		disp.register(new StateAdapter() {
			@Override
			public void onActivated(boolean success) {
				if (success) {
					activated.countDown();
				}
			}

			@Override
			public void onDeactivated(boolean success) {
				if (success) {
					deactivated.countDown();
				}
			}
		});

		disp.register(RecordingAction.class, new EventAdapter<>() {
			@Override
			public void onFinish(RecordingAction event, boolean success) {
				finished.countDown();
			}
		});

		top.activate();
		while (activated.getCount() > 0) {
			Runnable r = queue.poll(2, TimeUnit.SECONDS);
			assertTrue(r != null, "Timed out waiting for ManagedThread activation");
			r.run();
		}

		top.process(new RecordingAction("worker", true, log));
		while (finished.getCount() > 0) {
			Runnable r = queue.poll(2, TimeUnit.SECONDS);
			assertTrue(r != null, "Timed out waiting for ManagedThread action completion");
			r.run();
		}

		top.deactivate();
		while (deactivated.getCount() > 0) {
			Runnable r = queue.poll(2, TimeUnit.SECONDS);
			assertTrue(r != null, "Timed out waiting for ManagedThread deactivation");
			r.run();
		}

		assertEquals(List.of("exec:worker"), log);
	}

	@Test
	void sequenceActionExecutesInOrderStopsOnFailureAndProvidesReverseUndo() {
		List<String> log = new ArrayList<>();
		SequenceAction seq = new SequenceAction();
		seq.addAction(new RecordingAction("one", true, log));
		seq.addAction(new RecordingAction("two", true, log));
		seq.addAction(new RecordingAction("three", false, log));
		seq.addAction(new RecordingAction("four", true, log));

		assertFalse(seq.execute());
		assertEquals(List.of("exec:one", "exec:two", "exec:three"), log);

		Action undo = seq.getUndoAction();
		assertTrue(undo != null);
		assertTrue(undo.execute());
		assertEquals(List.of(
				"exec:one", "exec:two", "exec:three",
				"undo:four", "undo:three", "undo:two", "undo:one"), log);
	}

	@Test
	void parallelActionExecutesConcurrentlyAndAggregatesResults() {
		CountDownLatch bothEntered = new CountDownLatch(2);
		AtomicBoolean concurrent = new AtomicBoolean(false);

		Action a1 = new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean execute() {
				bothEntered.countDown();
				try {
					concurrent.compareAndSet(false, bothEntered.await(2, TimeUnit.SECONDS));
					return true;
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					return false;
				}
			}
		};

		Action a2 = new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean execute() {
				bothEntered.countDown();
				try {
					return bothEntered.await(2, TimeUnit.SECONDS);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					return false;
				}
			}
		};

		ParallelAction parallel = new ParallelAction(List.of(a1, a2));
		assertTrue(parallel.execute());
		assertTrue(concurrent.get());

		ParallelAction failingParallel = new ParallelAction(List.of(a1, new AbstractAction() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean execute() {
				bothEntered.countDown();
				return false;
			}
		}));
		assertFalse(failingParallel.execute());
	}

	@Test
	void loopActionRespectsMaxIterationsIntervalAndCancellation() {
		List<String> log = new ArrayList<>();
		LoopAction bounded = new LoopAction(new RecordingAction("tick", true, log), 5L, 3);
		assertTrue(bounded.execute());
		assertEquals(3, bounded.getExecutedIterations());
		assertEquals(List.of("exec:tick", "exec:tick", "exec:tick"), log);

		Action undo = bounded.getUndoAction();
		assertTrue(undo != null);
		assertTrue(undo.execute());
		assertEquals(6, log.size());

		final LoopAction[] holder = new LoopAction[1];
		holder[0] = new LoopAction(new AbstractAction() {
			private static final long serialVersionUID = 1L;
			private int count = 0;

			@Override
			public boolean execute() {
				count++;
				if (count == 2) {
					holder[0].cancel();
				}
				return true;
			}
		}, 10L, 10);

		assertFalse(holder[0].execute());
		assertEquals(2, holder[0].getExecutedIterations());
	}
}
