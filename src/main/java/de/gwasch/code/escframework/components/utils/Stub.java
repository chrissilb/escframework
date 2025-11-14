package de.gwasch.code.escframework.components.utils;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

import de.gwasch.code.escframework.components.events.InvocationEvent;

/**
 * A {@code Stub} sends {@code InvocationEvent}s which are usually handled by a
 * {@code Skeleton}. It receives feedback via {@code ReturnEvent}.
 */
public class Stub implements InvocationHandler {

	private boolean isServiceEntrance;

	/**
	 * Creates a {@code Stub}.
	 */
	public Stub() {
		isServiceEntrance = false;
	}

	/**
	 * Defines if the stub is an entry point to the service, e.g. the first
	 * extension of a service.
	 * 
	 * @param isServiceEntrance stub is service entrance
	 */
	public void setServiceEntrance(boolean isServiceEntrance) {
		this.isServiceEntrance = isServiceEntrance;
	}

	private MetaType getMetaType() {
		return InstanceAllocator.getSkeleton(this).getMetaType();
	}
	
	public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {

		assert getMetaType().getInterfaceType() == proxy.getClass().getInterfaces()[0];

		MetaMethod metaMethod = new MetaMethod(method);
		InvocationEvent ie = new InvocationEvent(proxy, metaMethod, args);

		if (!isServiceEntrance) {
			proxy = null;
		}

		Object retval = InstanceAllocator.getInvocationManager().invoke(proxy, ie);
		return retval;
	}

	
	public String toString() {
		return getMetaType().getInterfaceType().toString();
	}
}