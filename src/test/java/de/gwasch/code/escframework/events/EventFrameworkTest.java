package de.gwasch.code.escframework.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import de.gwasch.code.escframework.events.events.AbstractAction;
import de.gwasch.code.escframework.events.events.AbstractEvent;
import de.gwasch.code.escframework.events.events.Action;
import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.events.TransAction;
import de.gwasch.code.escframework.events.listeners.EventAdapter;
import de.gwasch.code.escframework.events.patterns.PatternMatcher;
import de.gwasch.code.escframework.events.patterns.RangeCondition;
import de.gwasch.code.escframework.events.patterns.Rule;
import de.gwasch.code.escframework.events.patterns.RuleBuilder;
import de.gwasch.code.escframework.events.processors.Dispatcher;
import de.gwasch.code.escframework.events.processors.Executor;
import de.gwasch.code.escframework.events.processors.Initializer;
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
	}
}
