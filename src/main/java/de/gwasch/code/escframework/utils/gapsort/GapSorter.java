package de.gwasch.code.escframework.utils.gapsort;

import java.util.List;

import de.gwasch.code.escframework.utils.combinatorics.Combination;
import de.gwasch.code.escframework.utils.combinatorics.Variation;
import de.gwasch.code.escframework.utils.gapsort.GapComparable.Result;

/**
 * Allows to sorts a list of GapComparables. 
 */
public class GapSorter {

	private GapSorter() {
	}

	/**
	 * Sorts a list of GapComparables. So the list can contain pairs of elements
	 * where the order between both does not matter.
	 * @param <T> the list element type
	 * @param list the list to sort
	 */
	public static <T extends GapComparable<? super T>> void sort(List<T> list) {

		if (list.size() < 2)
			return;

		MaskedList<T> mlist = new MaskedList<T>(list);
		Variation p = new Variation(list.size(), list.size(), false);

		for (int[] combi : p) {
			mlist.setMask(combi);

			if (isSorted(mlist)) {
				mlist.dissolveMask();
				break;
			}
		}
	}

	private static <T extends GapComparable<? super T>> boolean isSorted(List<T> list) {

		Combination c = new Combination(list.size(), 2, false);
		boolean sorted = true;

		for (int[] combi : c) {
			Result r = list.get(combi[0]).compareTo(list.get(combi[1]));
			if (r == Result.Greater) {
				sorted = false;
				break;
			}
		}

		return sorted;
	}
}
