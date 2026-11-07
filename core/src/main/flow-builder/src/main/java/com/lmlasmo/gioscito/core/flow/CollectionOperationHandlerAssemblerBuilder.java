package com.lmlasmo.gioscito.core.flow;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.crud.compiler.CreateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.DeleteHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.FindHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.HooksResolver;
import com.lmlasmo.gioscito.core.flow.crud.compiler.InterceptorsResolver;
import com.lmlasmo.gioscito.core.flow.crud.compiler.UpdateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssemblerBuilder;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CollectionOperationHandlerAssemblerBuilder {

	private CollectionContentProcessorMap contentProcessorMap;
	private InterceptorFactoryRegistry interceptorFactoryRegistry;
	private HookFactoryRegistry hookFactoryRegistry;
	private CollectionDataValidatorAssembler dataValidatorAssembler;
	
	public static CollectionOperationHandlerAssemblerBuilder newInstance() {		
		return new CollectionOperationHandlerAssemblerBuilder()
				.with(new CollectionContentProcessorMap(Set.of()))
				.with(InterceptorFactoryRegistry.open())
				.with(HookFactoryRegistry.open())
				.with(CollectionDataValidatorAssemblerBuilder.newInstance().build());
	}
	
	public CollectionOperationHandlerAssemblerBuilder with(CollectionContentProcessorMap contentProcessorMap) {
		this.contentProcessorMap = contentProcessorMap;
		return this;
	}
	
	public CollectionOperationHandlerAssemblerBuilder with(InterceptorFactoryRegistry registry) {
		this.interceptorFactoryRegistry = registry;
		return this;
	}
	
	public CollectionOperationHandlerAssemblerBuilder with(HookFactoryRegistry registry) {
		this.hookFactoryRegistry = registry;
		return this;
	}
	
	public CollectionOperationHandlerAssemblerBuilder with(CollectionDataValidatorAssembler assembler) {
		this.dataValidatorAssembler = assembler;
		return this;
	}
	
	public CollectionOperationHandlerAssembler build() {
		CloseableRegistry.closeAllIfOpen(interceptorFactoryRegistry, hookFactoryRegistry);
		
		InterceptorsResolver interceptorsResolver = new InterceptorsResolver(interceptorFactoryRegistry);
		HooksResolver hooksResolver = new HooksResolver(hookFactoryRegistry);
		
		CreateHandlerAssembler createAssembler = new CreateHandlerAssembler(contentProcessorMap, dataValidatorAssembler, interceptorsResolver, hooksResolver);
		FindHandlerAssembler findAssembler = new FindHandlerAssembler(interceptorsResolver, hooksResolver);
		UpdateHandlerAssembler updateAssembler = new UpdateHandlerAssembler(contentProcessorMap, dataValidatorAssembler, interceptorsResolver, hooksResolver);
		DeleteHandlerAssembler deleteAssembler = new DeleteHandlerAssembler(interceptorsResolver, hooksResolver);
		
		return new CollectionOperationHandlerAssembler(
				createAssembler,
				findAssembler,
				updateAssembler,
				deleteAssembler
				);
	}
	
}
