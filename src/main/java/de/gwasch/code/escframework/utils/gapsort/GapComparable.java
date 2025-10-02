package de.gwasch.code.escframework.utils.gapsort;

/**
 * Compares two objects. The result can also be {@code Unknown}.
 * 
 * @param <T> the type of objects that this object may be compared to
 */
public interface GapComparable<T extends GapComparable<?>> {

	/**
	 * Defines possible comparison results.
	 */
	enum Result {
		/**
		 * The object is greater than the other one.
		 */
		Greater,

		/**
		 * The object is lower than the other one.
		 */
		Lower,

		/**
		 * The object is equal to the other one.
		 */
		Equal,

		/**
		 * The order is unknown/undefined.
		 */
		Unknown
	}

	/**
	 * Compares this object with the specified object for order.
	 * 
	 * @param cmp the object to be compared
	 * @return the comparison result
	 */
	Result compareTo(T cmp);
}
