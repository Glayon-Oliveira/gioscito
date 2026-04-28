package com.lmlasmo.gioscito.core.flow;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.crud.compiler.CreateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.DeleteHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.FindHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.UpdateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.content.LockFieldConditionFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilterResolver;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssemblerBuilder;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CollectionOperationHandlerAssemblerBuilder {

	private CollectionContentProcessorMap contentProcessorMap;
	private InteceptorFactoryRegistry inteceptorFactoryRegistry;
	private HookFactoryRegistry hookFactoryRegistry;
	private CollectionDataValidatorAssembler dataValidatorAssembler;
	private LockFieldConditionFactoryRegistry conditionFactoryRegistry;
	
	public static CollectionOperationHandlerAssemblerBuilder newInstance() {		
		return new CollectionOperationHandlerAssemblerBuilder()
				.with(new CollectionContentProcessorMap(Set.of()))
				.with(InteceptorFactoryRegistry.open())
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
	
	public CollectionOperationHandlerAssemblerBuilder with(CollectionDataValidatorAssembler assembler) {
		this.dataValidatorAssembler = assembler;
		return this;
	}
	
	public CollectionOperationHandlerAssemblerBuilder with(LockFieldConditionFactoryRegistry registry) {
		this.conditionFactoryRegistry = registry;
		return this;
	}
	
	public CollectionOperationHandlerAssembler build() {
		if(!inteceptorFactoryRegistry.isClosed()) inteceptorFactoryRegistry.close();
		
		OutputFieldFilterResolver resolver = new OutputFieldFilterResolver(conditionFactoryRegistry);
		
		CreateHandlerAssembler createAssembler = new CreateHandlerAssembler(contentProcessorMap, dataValidatorAssembler, inteceptorFactoryRegistry, hookFactoryRegistry, resolver);
		FindHandlerAssembler findAssembler = new FindHandlerAssembler(inteceptorFactoryRegistry, hookFactoryRegistry, resolver);
		UpdateHandlerAssembler updateAssembler = new UpdateHandlerAssembler(contentProcessorMap, dataValidatorAssembler, inteceptorFactoryRegistry, hookFactoryRegistry, resolver);
		DeleteHandlerAssembler deleteAssembler = new DeleteHandlerAssembler(inteceptorFactoryRegistry, hookFactoryRegistry);
		
		return new CollectionOperationHandlerAssembler(
				createAssembler,
				findAssembler,
				updateAssembler,
				deleteAssembler
				);
	}
	
}
