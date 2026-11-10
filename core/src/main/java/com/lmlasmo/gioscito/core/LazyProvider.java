package com.lmlasmo.gioscito.core;

import java.util.function.BiConsumer;

public interface LazyProvider<T> {

	public T get();
	
	public boolean isInitialized();
	
	public boolean isFinished();
	
	public void onChange(BiConsumer<T, Boolean> callback);
	
}
