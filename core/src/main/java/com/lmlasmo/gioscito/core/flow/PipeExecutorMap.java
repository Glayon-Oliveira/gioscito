package com.lmlasmo.gioscito.core.flow;

import java.util.Collection;

import com.lmlasmo.gioscito.core.util.RegistryMap;

import lombok.NonNull;

public class PipeExecutorMap extends RegistryMap<String, PipeExecutor> {

	public PipeExecutorMap(@NonNull Collection<PipeExecutor> values) {
		super(values, (e) -> e.getName());
	}

}
