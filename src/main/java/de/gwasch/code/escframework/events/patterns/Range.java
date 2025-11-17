package de.gwasch.code.escframework.events.patterns;

import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;

import de.gwasch.code.escframework.events.events.Event;

/**
 * A {@code Range} collects events up to a certain number and with a certain
 * maximum age.
 * 
 * @see TriggerEventControl
 * @see PatternMatcher
 */
public class Range {

	private int maxSize;
	private long maxAge;

	// NOTE: events are in descending order form latest to oldest.
	private List<Event> events;

	/**
	 * Creates a {@code Range}.
	 * 
	 * @param maxSize the maximum size
	 * @param maxAge  the maximum age in ms
	 */
	public Range(int maxSize, long maxAge) {
		this.maxSize = maxSize;
		this.maxAge = maxAge;

		events = new LinkedList<>();
	}

	/**
	 * Adds a new event to the range. If this leads to an exceedance of the range
	 * the event with the oldest push time gets kicked out.
	 * 
	 * @param event the event to add
	 */
	public void add(Event event) {

		if (maxAge >= 0) {
			long currentTime = System.currentTimeMillis();
			long obsoleteTime = currentTime - maxAge;

			if (event.getPushTime() < obsoleteTime) {
				return;
			}

			cleanUp(currentTime);
		}

		boolean inserted = false;

		if (events.size() > 0) {
			for (ListIterator<Event> it = events.listIterator(); it.hasNext();) {
				Event e = it.next();
				if (e.getPushTime() > event.getPushTime()) {
					continue;
				} else {
					it.add(event);
					inserted = true;
					break;
				}
			}
		}

		if (!inserted) {
			events.add(event);
		}

		if (events.size() > maxSize) {
			events.remove(0);
		}
	}

	// todo, müsste eigentlich benötigt werden?
//	public void cleanUp() {
//		if (maxAge >= 0) {
//			long currentTime = System.currentTimeMillis();
//			cleanUp(currentTime);
//		}
//	}

	private void cleanUp(long currentTime) {
		assert maxAge >= 0;

		long obsoleteTime = currentTime - maxAge;

		for (ListIterator<Event> it = events.listIterator(events.size()); it.hasPrevious();) {
			Event e = it.previous();
			if (e.getPushTime() < obsoleteTime) {
				it.remove();
			} else {
				break;
			}
		}
	}

	/**
	 * Removes all events from the buffer.
	 */
	public void clear() {
		events.clear();
	}

	/**
	 * Removes the oldest event of the range.
	 * 
	 * @return the removed event
	 */
	public Event removeOldest() {
		return events.remove(events.size() - 1);
	}

	/**
	 * Returns the amount of covered events.
	 * 
	 * @return the amount of events
	 */
	public int getSize() {
		return events.size();
	}
}
