package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import com.lmlasmo.gioscito.core.SchemaProvider;
import com.lmlasmo.gioscito.core.schema.FullSchema;

import lombok.Getter;
import lombok.NonNull;

public class SchemaProviderImpl implements SchemaProvider {
	
	private FullSchema fullSchema;
	
	@Getter private boolean finished = false;
	
	private List<BiConsumer<FullSchema, Boolean>> callbacks = new ArrayList<>();
	
	void setFullSchema(@NonNull FullSchema fullSchema, boolean finished) {
		this.fullSchema = fullSchema;
		this.finished = finished;
		
		callbacks.forEach(cb -> cb.accept(fullSchema, finished));
	}
	
	public FullSchema get() {
		return this.fullSchema;
	}

	@Override
	public boolean isInitialized() {
		return this.fullSchema != null;
	}

	@Override
	public void onChange(BiConsumer<FullSchema, Boolean> callback) {
		this.callbacks.add(callback);
	}

}
