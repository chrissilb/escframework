package de.gwasch.code.escframework.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import de.gwasch.code.escframework.events.listeners.EventAdapter;
import de.gwasch.code.escframework.node.LifecycleState;
import de.gwasch.code.escframework.states.aggregations.AvgAggregation;
import de.gwasch.code.escframework.states.aggregations.MaxAggregation;
import de.gwasch.code.escframework.states.aggregations.MinAggregation;
import de.gwasch.code.escframework.states.aggregations.SumAggregation;
import de.gwasch.code.escframework.states.events.TransitionEvent;
import de.gwasch.code.escframework.states.states.AddState;
import de.gwasch.code.escframework.states.states.AggregateState;
import de.gwasch.code.escframework.states.states.DependencyType;
import de.gwasch.code.escframework.states.states.DivideState;
import de.gwasch.code.escframework.states.states.ISState;
import de.gwasch.code.escframework.states.states.MultiplyState;
import de.gwasch.code.escframework.states.states.SimpleState;
import de.gwasch.code.escframework.states.states.SubtractState;
import de.gwasch.code.escframework.states.states.SwitchedState;
import de.gwasch.code.escframework.states.transitionmodes.SequentialTransitionMode;

class StateFrameworkTest {

	@Test
	void arithmeticStatesComputeDerivedValuesReactively() {
		SimpleState<Integer> a = new SimpleState<>(Integer.class, "a", 12);
		SimpleState<Integer> b = new SimpleState<>(Integer.class, "b", 4);

		AddState<Integer> sum = new AddState<>(Integer.class, "sum", a, b);
		SubtractState<Integer> diff = new SubtractState<>(Integer.class, "diff", a, b);
		MultiplyState<Integer> prod = new MultiplyState<>(Integer.class, "prod", a, b);
		DivideState<Integer> quot = new DivideState<>(Integer.class, "quot", a, b);

		assertEquals(16, sum.getValue());
		assertEquals(8, diff.getValue());
		assertEquals(48, prod.getValue());
		assertEquals(3, quot.getValue());

		a.setValue(20);
		b.setValue(5);

		assertEquals(25, sum.getValue());
		assertEquals(15, diff.getValue());
		assertEquals(100, prod.getValue());
		assertEquals(4, quot.getValue());
	}

	@Test
	void aggregateStatesSupportMinMaxAvgAndSum() {
		SimpleState<Integer> c1 = new SimpleState<>(Integer.class, "c1", 10);
		SimpleState<Integer> c2 = new SimpleState<>(Integer.class, "c2", 20);
		SimpleState<Integer> c3 = new SimpleState<>(Integer.class, "c3", 30);

		AggregateState<Integer> minState = new AggregateState<>(Integer.class, "min", new MinAggregation<>());
		AggregateState<Integer> maxState = new AggregateState<>(Integer.class, "max", new MaxAggregation<>());
		AggregateState<Integer> avgState = new AggregateState<>(Integer.class, "avg",
				new AvgAggregation<>(Integer.class));
		AggregateState<Integer> sumState = new AggregateState<>(Integer.class, "sum",
				new SumAggregation<>(Integer.class));

		for (AggregateState<Integer> agg : List.of(minState, maxState, avgState, sumState)) {
			agg.addChildState(c1);
			agg.addChildState(c2);
			agg.addChildState(c3);
		}

		assertEquals(10, minState.getValue());
		assertEquals(30, maxState.getValue());
		assertEquals(20, avgState.getValue());
		assertEquals(60, sumState.getValue());

		c1.setValue(40);
		assertEquals(20, minState.getValue());
		assertEquals(40, maxState.getValue());
		assertEquals(30, avgState.getValue());
		assertEquals(90, sumState.getValue());
	}

	@Test
	void switchedStateSwitchesBetweenPrimaryAndSecondaryWithoutListenerLeaks() {
		SimpleState<String> primary = new SimpleState<>(String.class, "primary", "P1");
		SimpleState<String> secondary = new SimpleState<>(String.class, "secondary", "S1");
		SwitchedState<String> switched = new SwitchedState<>(String.class, "switched", primary, secondary);

		assertTrue(switched.isPrimaryStateSet());
		assertEquals("P1", switched.getValue());

		secondary.setValue("S2");
		assertEquals("P1", switched.getValue());

		primary.setValue("P2");
		assertEquals("P2", switched.getValue());

		switched.setPrimaryStateSet(false);
		assertFalse(switched.isPrimaryStateSet());
		assertEquals("S2", switched.getValue());

		primary.setValue("P3");
		assertEquals("S2", switched.getValue());

		secondary.setValue("S3");
		assertEquals("S3", switched.getValue());

		switched.setPrimaryStateSet(true);
		assertTrue(switched.isPrimaryStateSet());
		assertEquals("P3", switched.getValue());
	}

	@Test
	void stateValueComparisonUsesEqualsOutsideIntegerCache() {
		SimpleState<Integer> state = new SimpleState<>(Integer.class, "largeIntState", 0);
		AtomicInteger transitionCount = new AtomicInteger(0);
		EventAdapter<TransitionEvent<Integer>> listener = new EventAdapter<>() {
			@Override
			public boolean onProcess(TransitionEvent<Integer> event) {
				transitionCount.incrementAndGet();
				return true;
			}
		};

		state.registerTransitionListener(listener);
		try {
			state.setValue(Integer.valueOf(1000));
			state.setValue(Integer.parseInt("1000"));
			assertEquals(1, transitionCount.get());
		} finally {
			state.unregisterTransitionListener(listener);
		}
	}

	@Test
	void isStateSequentialModeActivityHandlerAndDependencies() {
		ISState<LifecycleState> service = new ISState<>(LifecycleState.class, "service");
		ISState<LifecycleState> db = new ISState<>(LifecycleState.class, "db");

		service.setTransitionMode(new SequentialTransitionMode<>());
		db.setTransitionMode(new SequentialTransitionMode<>());
		service.setValue(LifecycleState.Deployed);
		db.setValue(LifecycleState.Deployed);

		service.addDependency(db, DependencyType.Active, DependencyType.Active);

		List<LifecycleState> serviceSteps = new ArrayList<>();
		AtomicBoolean allowActivate = new AtomicBoolean(false);

		service.setActivityHandler((targetValue, currentValue) -> {
			if (targetValue == LifecycleState.Active && !allowActivate.get()) {
				return false;
			}
			serviceSteps.add(targetValue);
			return true;
		});

		service.setValue(LifecycleState.Active);
		assertEquals(LifecycleState.Initialized, service.getValue());
		assertEquals(List.of(LifecycleState.Created, LifecycleState.Initialized), serviceSteps);

		db.setValue(LifecycleState.Active);
		allowActivate.set(true);
		service.setValue(LifecycleState.Active);
		assertEquals(LifecycleState.Active, service.getValue());
		assertEquals(LifecycleState.Active, db.getValue());
	}

	@Test
	void registerAndUnregisterAnyTransitionListener() {
		SimpleState<Integer> state = new SimpleState<>(Integer.class, "anyListenerState", 0);
		List<Object> observed = new ArrayList<>();

		EventAdapter<TransitionEvent<?>> listener = new EventAdapter<>() {
			@Override
			public boolean onProcess(TransitionEvent<?> event) {
				observed.add(event.getNewValue());
				return true;
			}
		};

		state.registerAnyTransitionListener(listener);
		state.setValue(1);
		state.unregisterAnyTransitionListener(listener);
		state.setValue(2);

		assertEquals(List.of(1), observed);
	}

	@Test
	void sequentialStateTransactionModeRollsBackOnActivityFailure() {
		SimpleState<LifecycleState> simple = new SimpleState<>(LifecycleState.class, "txSimple", LifecycleState.Deployed);
		simple.setTransitionMode(new SequentialTransitionMode<>());
		simple.setTransactionMode(true);
		assertTrue(simple.isTransactionMode());

		List<String> simpleTrace = new ArrayList<>();
		simple.setActivityHandler((target, current) -> {
			simpleTrace.add(current + "->" + target);
			return target != LifecycleState.Active;
		});

		simple.setValue(LifecycleState.Active);
		assertEquals(LifecycleState.Deployed, simple.getValue());
		assertEquals(List.of(
				"Deployed->Created",
				"Created->Initialized",
				"Initialized->Active",
				"Initialized->Created",
				"Created->Deployed"), simpleTrace);

		ISState<LifecycleState> composite = new ISState<>(LifecycleState.class, "txComposite");
		composite.setTransitionMode(new SequentialTransitionMode<>());
		composite.setTransactionMode(true);
		assertTrue(composite.isTransactionMode());

		List<String> compositeTrace = new ArrayList<>();
		composite.setActivityHandler((target, current) -> {
			compositeTrace.add(current + "->" + target);
			return target != LifecycleState.Active;
		});

		composite.setValue(LifecycleState.Active);
		assertEquals(LifecycleState.Deployed, composite.getValue());
		assertEquals(List.of(
				"Deployed->Created",
				"Created->Initialized",
				"Initialized->Active",
				"Initialized->Created",
				"Created->Deployed"), compositeTrace);
	}
}
