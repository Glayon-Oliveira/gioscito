package com.lmlasmo.gioscito.core.flow;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.crud.compiler.CreateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.DeleteHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.FindHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.HooksResolver;
import com.lmlasmo.gioscito.core.flow.crud.compiler.InteceptorsResolver;
import com.lmlasmo.gioscito.core.flow.crud.compiler.UpdateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssemblerBuilder;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CollectionOperationHandlerAssemblerBuilder {

	private CollectionContentProcessorMap contentProcessorMap;
	private InteceptorFactoryRegistry inteceptorFactoryRegistry;
	private HookFactoryRegistry hookFactoryRegistry;
	private CollectionDataValidatorAssembler dataValidatorAssembler;
	
	public static CollectionOperationHandlerAssemblerBuilder newInstance() {		
		return new CollectionOperationHandlerAssemblerBuilder()
				.with(new CollectionContentProcessorMap(Set.of()))
				.with(InteceptorFactoryRegistry.open())
				.with(HookFactoryRegistry.open())
				.with(CollectionDataValidatorAssemblerBuilder.newInstance().build());
	}
	
	public CollectionOperationHandlerAssemblerBuilder with(CollectionContentProcessorMap contentProcessorMap) {
		this.contentProcessorMap = contentProcessorMap;
		return this;
	}
	
	public CollectionOperationHandlerAssemblerBuilder with(InteceptorFactoryRegistry registry) {
		this.inteceptorFactoryRegistry = registry;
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
		CloseableRegistry.closeAllIfOpen(inteceptorFactoryRegistry, hookFactoryRegistry);
		
		InteceptorsResolver inteceptorsResolver = new InteceptorsResolver(inteceptorFactoryRegistry);
		HooksResolver hooksResolver = new HooksResolver(hookFactoryRegistry);
		
		CreateHandlerAssembler createAssembler = new CreateHandlerAssembler(contentProcessorMap, dataValidatorAssembler, inteceptorsResolver, hooksResolver);
		FindHandlerAssembler findAssembler = new FindHandlerAssembler(inteceptorsResolver, hooksResolver);
		UpdateHandlerAssembler updateAssembler = new UpdateHandlerAssembler(contentProcessorMap, dataValidatorAssembler, inteceptorsResolver, hooksResolver);
		DeleteHandlerAssembler deleteAssembler = new DeleteHandlerAssembler(inteceptorsResolver, hooksResolver);
		
		return new CollectionOperationHandlerAssembler(
				createAssembler,
				findAssembler,
				updateAssembler,
				deleteAssembler
				);
	}
	
}
