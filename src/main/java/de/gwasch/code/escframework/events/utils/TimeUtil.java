package de.gwasch.code.escframework.events.utils;

import java.text.SimpleDateFormat;

import de.gwasch.code.escframework.events.events.Event;

/**
 * Provides time-specific utility functions.
 */
public class TimeUtil {
	
	private TimeUtil() {
	}
	
	/**
	 * Sets the push time of an {@link Event}.
	 * @param event the event
	 * @param delayInMillis the time span in milliseconds
	 */
	public static void setPushTime(Event event, int delayInMillis) {
		long pushTime = System.currentTimeMillis() + delayInMillis;
		event.setPushTime(pushTime);
	}
	
	/**
	 * Provides a string representation of the current time in the format "HH:mm:ss:SSS".
	 * @see SimpleDateFormat
	 * @return the string representation of the current time
	 */
	public static String timestamp() {
		final SimpleDateFormat datefmt = new SimpleDateFormat("HH:mm:ss:SSS");
		return datefmt.format(System.currentTimeMillis());
	}
}
