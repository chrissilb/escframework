package de.gwasch.code.escframework.utils.logging;

import org.slf4j.LoggerFactory;

import de.gwasch.code.escframework.events.events.Event;
import de.gwasch.code.escframework.events.processors.Processor;

/**
 * A {@code Logger} forwards messages to SLF4J at debug level if they are
 * accepted by {@link #filters}.
 */
public class Logger {

	private static final org.slf4j.Logger SLF4J_LOGGER = LoggerFactory.getLogger(Logger.class);

	private Logger() {	
	}
	
	/**
	 * The log filters.
	 */
	public static Filters filters;

	static {
		filters = new Filters();
		filters.add(".*", true);
	}

	/**
	 * Logs a message if it is accepted by filters.
	 * 
	 * @param message the log message
	 */
	public static void log(String message) {
		if (filters != null) {
			if (!filters.accept(message))
				return;
		}

		SLF4J_LOGGER.debug(message);
	}

	/**
	 * Logs a message if it is accepted by filters.
	 * 
	 * @param context   the context of the message
	 * @param processor the processor
	 * @param event     the event to log
	 */
	public static void log(String context, Processor<?> processor, Event event) {
//		log(context + ": " + processor + ": " + threadToString() + ": " + event);
	}
}
