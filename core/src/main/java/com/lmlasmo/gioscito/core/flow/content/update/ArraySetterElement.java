package com.lmlasmo.gioscito.core.flow.content.update;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@NoArgsConstructor
public class ArraySetterElement implements SetterElement, List<PrimarySetterElement> {
	
	private List<PrimarySetterElement> values = new ArrayList<>();
	
	@Getter
	@Setter(AccessLevel.PACKAGE)
	private SetterElement parent;
	
	public ArraySetterElement(@NonNull List<? extends PrimarySetterElement> values) {
		this.values.addAll(values);
		
		if(this.values.contains(null)) {
			throw new NullPointerException("The values contains null");
		}
		
		this.values.forEach(v -> SetterElement.setParent(v, this));
	}
	
	ArraySetterElement(@NonNull List<? extends PrimarySetterElement> values, SetterElement parent) {
		this(values);
		
		this.parent = parent;
	}
	
	
	@Override
	public int size() {
		return values.size();
	}

	@Override
	public boolean isEmpty() {
		return values.isEmpty();
	}

	@Override
	public boolean contains(Object o) {
		return values.contains(o);
	}

	@Override
	public Iterator<PrimarySetterElement> iterator() {
		return values.iterator();
	}

	@Override
	public Object[] toArray() {
		return values.toArray();
	}

	@Override
	public <T> T[] toArray(@NonNull T[] a) {
		return values.toArray(a);
	}

	@Override
	public boolean add(@NonNull PrimarySetterElement e) {
		SetterElement.setParent(e, this);
		return values.add(e);
	}

	@Override
	public boolean remove(Object o) {
		boolean removed = values.remove(o);
		
		if(o instanceof SetterElement e) {
			SetterElement.removeParentOf(e);
		}
		
		return removed;
	}

	@Override
	public boolean containsAll(@NonNull Collection<?> c) {
		return values.containsAll(c);
	}

	@Override
	public boolean addAll(@NonNull Collection<? extends PrimarySetterElement> c) {
		boolean included = values.addAll(c);
		
		if(values.contains(null)) {
			throw new NullPointerException("The values contains null");
		}
		
		c.forEach(e -> SetterElement.setParent(e, this));
		
		return included;
	}

	@Override
	public boolean addAll(int index, @NonNull  Collection<? extends PrimarySetterElement> c) {
		boolean included = values.addAll(index, c);
		
		if(values.contains(null)) {
			throw new NullPointerException("The values contains null");
		}
		
		c.forEach(e -> SetterElement.setParent(e, this));
		
		return included;
	}

	@Override
	public boolean removeAll(@NonNull Collection<?> c) {
		boolean removed = values.removeAll(c);
		
		c.forEach(o -> {
			if(o instanceof SetterElement e) {
				SetterElement.removeParentOf(e);
			}
		});
		
		return removed;
	}

	@Override
	public boolean retainAll(@NonNull Collection<?> c) {
		return values.retainAll(c);
	}

	@Override
	public void clear() {
		values.clear();
	}

	@Override
	public PrimarySetterElement get(int index) {
		return values.get(index);
	}

	@Override
	public PrimarySetterElement set(int index, @NonNull PrimarySetterElement element) {
		PrimarySetterElement old = values.set(index, element);
		
		SetterElement.setParent(element, this);
		
		if(old != null) {
			SetterElement.removeParentOf(old);
		}
		
		return old;
	}

	@Override
	public void add(int index, @NonNull PrimarySetterElement element) {
		SetterElement.setParent(element, this);
		
		values.add(index, element);
	}

	@Override
	public PrimarySetterElement remove(int index) {
		PrimarySetterElement removed = values.remove(index);
		
		if(removed != null) {
			SetterElement.removeParentOf(removed);
		}
		
		return removed;
	}

	@Override
	public int indexOf(Object o) {
		return values.indexOf(o);
	}

	@Override
	public int lastIndexOf(Object o) {
		return values.lastIndexOf(o);
	}

	@Override
	public ListIterator<PrimarySetterElement> listIterator() {
		return values.listIterator();
	}

	@Override
	public ListIterator<PrimarySetterElement> listIterator(int index) {
		return values.listIterator(index);
	}

	@Override
	public List<PrimarySetterElement> subList(int fromIndex, int toIndex) {
		return values.subList(fromIndex, toIndex);
	}
	
}