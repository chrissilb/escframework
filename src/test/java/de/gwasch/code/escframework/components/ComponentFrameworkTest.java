package de.gwasch.code.escframework.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import de.gwasch.code.escframework.components.events.InvocationEvent;
import de.gwasch.code.escframework.components.events.ReturnEvent;
import de.gwasch.code.escframework.components.utils.InvocationManager;
import de.gwasch.code.escframework.components.utils.MetaMethod;
import de.gwasch.code.escframework.components.utils.MetaType;
import de.gwasch.code.escframework.components.utils.ProxyWrapper;
import de.gwasch.code.escframework.components.utils.ServiceStack;
import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.listeners.EventAdapter;
import de.gwasch.code.escframework.events.processors.Dispatcher;
import de.gwasch.code.escframework.events.processors.Processor;
import de.gwasch.code.escframework.events.streams.EventInputStream;
import de.gwasch.code.escframework.events.streams.EventOutputStream;
import de.gwasch.code.escframework.events.utils.PNBuilder;
import de.gwasch.code.escframework.utils.combinatorics.Combination;
import de.gwasch.code.escframework.utils.combinatorics.Variation;
import de.gwasch.code.escframework.utils.gapsort.GapComparable;
import de.gwasch.code.escframework.utils.gapsort.GapSorter;
import de.gwasch.code.escframework.utils.logging.Filter;
import de.gwasch.code.escframework.utils.logging.Filters;

class ComponentFrameworkTest {

	interface SampleService {
		String greet(String name);

		void fail();
	}

	private static class TestException extends RuntimeException {
		private static final long serialVersionUID = 1L;

		TestException(String message) {
			super(message);
		}
	}

	private static class GapItem implements GapComparable<GapItem> {
		private final int group;

		GapItem(int group) {
			this.group = group;
		}

		@Override
		public Result compareTo(GapItem cmp) {
			if (group == 0 && cmp.group == 1 || group == 1 && cmp.group == 2) {
				return Result.Lower;
			}
			if (group == 1 && cmp.group == 0 || group == 2 && cmp.group == 1) {
				return Result.Greater;
			}
			return Result.Unknown;
		}
	}

	@Test
	void invocationManagerHandlesReturnValueAndExceptionsViaStreams() throws Exception {
		Dispatcher<Event> dispatcher = new Dispatcher<>("invDispatcher");
		Processor<Event> pn = new PNBuilder<Event>("inv").add(dispatcher).top();
		pn.activate();

		EventOutputStream<InvocationEvent> out = new EventOutputStream<>(pn);
		EventInputStream<ReturnEvent> in = new EventInputStream<>();
		dispatcher.register(ReturnEvent.class, in.getEventHandler());

		SampleService proxy = (SampleService) Proxy.newProxyInstance(
				SampleService.class.getClassLoader(),
				new Class<?>[] { SampleService.class },
				(p, m, args) -> {
					if ("hashCode".equals(m.getName())) {
						return System.identityHashCode(p);
					}
					if ("equals".equals(m.getName())) {
						return p == args[0];
					}
					if ("toString".equals(m.getName())) {
						return "SampleServiceProxy";
					}
					return null;
				});

		dispatcher.register(InvocationEvent.class, new EventAdapter<>() {
			@Override
			public boolean onProcess(InvocationEvent event) {
				String methodName = event.getMethod().getName();
				ReturnEvent ret;
				if ("greet".equals(methodName)) {
					ret = new ReturnEvent(proxy, event, "Hello " + event.getArgs()[0], null);
				} else {
					ret = new ReturnEvent(proxy, event, null, new TestException("boom"));
				}
				pn.process(ret);
				return true;
			}
		});

		InvocationManager manager = new InvocationManager();
		manager.setStreams(in, out);

		Method greetMethod = SampleService.class.getMethod("greet", String.class);
		InvocationEvent greetEvent = new InvocationEvent(proxy, new MetaMethod(greetMethod), new Object[] { "ESC" });
		assertEquals("Hello ESC", manager.invoke(proxy, greetEvent));

		Method failMethod = SampleService.class.getMethod("fail");
		InvocationEvent failEvent = new InvocationEvent(proxy, new MetaMethod(failMethod), new Object[0]);
		TestException ex = assertThrows(TestException.class, () -> manager.invoke(proxy, failEvent));
		assertEquals("boom", ex.getMessage());
	}

	@Test
	void combinationAndVariationEnumerateExpectedCounts() {
		Combination comb = new Combination(4, 2, false);
		assertEquals(6, comb.getCount());
		List<int[]> combResults = new ArrayList<>();
		for (int[] tuple : comb) {
			combResults.add(Arrays.copyOf(tuple, tuple.length));
		}
		assertEquals(6, combResults.size());

		Variation varWithRep = new Variation(3, 2, true);
		assertEquals(9, varWithRep.getCount());
		int count = 0;
		for (@SuppressWarnings("unused") int[] tuple : varWithRep) {
			count++;
		}
		assertEquals(9, count);
	}

	@Test
	void gapSorterOrdersPartiallyComparableItems() {
		GapItem g2 = new GapItem(2);
		GapItem g0 = new GapItem(0);
		GapItem g1 = new GapItem(1);

		List<GapItem> items = new ArrayList<>(List.of(g2, g0, g1));
		GapSorter.sort(items);

		assertEquals(0, items.get(0).group);
		assertEquals(1, items.get(1).group);
		assertEquals(2, items.get(2).group);
		assertTrue(items.get(0).compareTo(items.get(1)) == GapComparable.Result.Lower);
	}

	@Test
	void serviceStackIsThreadIsolatedAndCleanedUpOnException() throws Exception {
		AtomicReference<Object> foundInThread1 = new AtomicReference<>();
		AtomicReference<Object> foundInThread2 = new AtomicReference<>();
		CountDownLatch bothPushed = new CountDownLatch(2);

		Thread t1 = new Thread(() -> {
			ServiceStack.push("service-thread-1");
			ServiceStack.push(Integer.valueOf(1));
			bothPushed.countDown();
			try {
				bothPushed.await(2, TimeUnit.SECONDS);
				foundInThread1.set(ServiceStack.find(String.class));
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			} finally {
				ServiceStack.poll();
				ServiceStack.poll();
			}
		});

		Thread t2 = new Thread(() -> {
			ServiceStack.push("service-thread-2");
			ServiceStack.push(Integer.valueOf(2));
			bothPushed.countDown();
			try {
				bothPushed.await(2, TimeUnit.SECONDS);
				foundInThread2.set(ServiceStack.find(String.class));
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			} finally {
				ServiceStack.poll();
				ServiceStack.poll();
			}
		});

		t1.start();
		t2.start();
		t1.join(3000);
		t2.join(3000);

		assertEquals("service-thread-1", foundInThread1.get());
		assertEquals("service-thread-2", foundInThread2.get());

		InvocationManager failingManager = new InvocationManager();
		failingManager.setStreams(new EventInputStream<>(), new EventOutputStream<>(new PNBuilder<Event>("fail").add(new Dispatcher<>("d")).top()) {
			@Override
			public void writeEvent(InvocationEvent event) {
				throw new IllegalStateException("stream-write-failed");
			}
		});
		SampleService proxy = (SampleService) Proxy.newProxyInstance(
				SampleService.class.getClassLoader(),
				new Class<?>[] { SampleService.class },
				(p, m, args) -> null);
		InvocationEvent evt = new InvocationEvent(proxy, new MetaMethod(SampleService.class.getMethod("fail")), new Object[0]);
		assertThrows(IllegalStateException.class, () -> failingManager.pureInvoke(proxy, evt));
		assertNull(ServiceStack.poll());
	}

	@Test
	void equalsContractsRejectNullAndIncompatibleTypes() throws Exception {
		MetaMethod mm = new MetaMethod(SampleService.class.getMethod("fail"));
		assertFalse(mm.equals(null));
		assertFalse(mm.equals("other"));

		MetaType mt = new MetaType();
		assertFalse(mt.equals(null));
		assertFalse(mt.equals("other"));

		Proxy proxy = (Proxy) Proxy.newProxyInstance(
				SampleService.class.getClassLoader(),
				new Class<?>[] { SampleService.class },
				(p, m, args) -> null);
		ProxyWrapper pw = new ProxyWrapper(proxy);
		assertFalse(pw.equals(null));
		assertFalse(pw.equals("other"));
		assertSame(pw, pw);

		Filter f1 = new Filter(".*abc.*", true, false);
		Filter f2 = new Filter(".*abc.*", true, false);
		assertFalse(f1.equals(null));
		assertFalse(f1.equals("other"));
		assertEquals(f1, f2);
		assertEquals(f1.hashCode(), f2.hashCode());

		Filters fs1 = new Filters();
		fs1.add(".*", true);
		Filters fs2 = new Filters();
		fs2.add(".*", true);
		assertFalse(fs1.equals(null));
		assertFalse(fs1.equals("other"));
		assertEquals(fs1, fs2);
		assertEquals(fs1.hashCode(), fs2.hashCode());
	}
}
