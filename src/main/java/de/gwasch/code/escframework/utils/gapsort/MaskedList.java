package de.gwasch.code.escframework.utils.gapsort;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * Provides a list which has a mask. The mask defines the positions of the list
 * elements. After setting a mask the elements are ordered according the mask
 * positions once {@code dissolveMask} is called.
 * 
 * @param <E> the list elements type
 */
public class MaskedList<E> implements List<E> {

	private List<E> base;
	private int[] mask;

	/**
	 * Creates a {@code MaskedList}.
	 * 
	 * @param base the base list
	 */
	public MaskedList(List<E> base) {
		this.base = base;
		mask = null;
	}

	/**
	 * Sets the mask which defines the order of the list elements.
	 * 
	 * @param mask the mask
	 */
	public void setMask(int[] mask) {
		this.mask = mask;
	}

	/**
	 * Reorders the list according to the mask.
	 */
	public void dissolveMask() {

		List<E> clone = new ArrayList<E>();

		for (int i = 0; i < base.size(); i++) {
			clone.add(base.get(i));
		}

		for (int i = 0; i < mask.length; i++) {
			base.set(i, clone.get(mask[i]));
		}
	}

	public int size() {
		return base.size();
	}

	public boolean isEmpty() {
		return base.isEmpty();
	}

	public boolean contains(Object o) {
		return base.contains(o);
	}

	public Iterator<E> iterator() {
		return base.iterator();
	}

	public Object[] toArray() {
		return base.toArray();
	}

	public <T> T[] toArray(T[] a) {
		return base.toArray(a);
	}

	public boolean add(E e) {
		return base.add(e);
	}

	public boolean remove(Object o) {
		return base.remove(o);
	}

	public boolean containsAll(Collection<?> c) {
		return base.containsAll(c);
	}

	public boolean addAll(Collection<? extends E> c) {
		return base.addAll(c);
	}

	public boolean addAll(int index, Collection<? extends E> c) {
		return base.addAll(mask[index], c);
	}

	public boolean removeAll(Collection<?> c) {
		return base.removeAll(c);
	}

	public boolean retainAll(Collection<?> c) {
		return base.retainAll(c);
	}

	public void clear() {
		base.clear();
	}

	public E get(int index) {
		return base.get(mask[index]);
	}

	public E set(int index, E element) {
		return base.set(mask[index], element);
	}

	public void add(int index, E element) {
		base.add(mask[index], element);
	}

	public E remove(int index) {
		return base.remove(mask[index]);
	}

	public int indexOf(Object o) {
		return mask[base.indexOf(o)];
	}

	public int lastIndexOf(Object o) {
		return mask[base.lastIndexOf(o)];
	}

	public ListIterator<E> listIterator() {
		return base.listIterator();
	}

	public ListIterator<E> listIterator(int index) {
		return base.listIterator(mask[index]);
	}

	public List<E> subList(int fromIndex, int toIndex) {
		return base.subList(mask[fromIndex], mask[toIndex]);
	}
}
