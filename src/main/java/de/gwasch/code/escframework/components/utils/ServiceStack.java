package de.gwasch.code.escframework.components.utils;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

/**
 * A {@code ServiceStack} provides an invocation stack of services. A service
 * instance is the first component instance of a service. This might be the
 * outer extension.
 */
public class ServiceStack {
	private static Deque<Object> stack = new ArrayDeque<>();

	private ServiceStack() {
	}
	
//	public static boolean isEmpty() {
//		return stack.isEmpty();
//	}

	/**
	 * pushes a service onto the stack
	 * 
	 * @param service the service instance
	 */
	public static void push(Object service) {
		stack.push(service);
	}

	/**
	 * Retrieves an removes the top of the stack.
	 * 
	 * @return the top of the stack
	 */
	public static Object poll() {
		return stack.poll();
	}

//	/**
//	 * Retrieves, but not removes, the top of the stack.
//	 * @return the top of the stack
//	 */
//	public static Object peek() {
//		return stack.peek();
//	}

	/**
	 * Searches for a service on the stack which is assignment-compatible to
	 * {@code cls} and if available returns it.
	 * 
	 * @param cls the type of service to search for
	 * @return the found service instance or {@code null}.
	 */
	public static Object find(Class<?> cls) {

		Iterator<Object> it = stack.iterator();
		if (!it.hasNext()) {
			return null;
		}
		it.next();

		while (it.hasNext()) {
			Object entry = it.next();

			if (cls.isInstance(entry)) {
				return entry;
			}
		}

		return null;
	}

//	public static Iterator<Object> iterator() {
//		return stack.iterator();
//	}
}
