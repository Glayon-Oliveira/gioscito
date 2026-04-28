package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.UpdateHandler;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilter;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilterResolver;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnUpdate;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateHandlerAssembler {

	@NonNull private CollectionContentProcessorMap processorMap;
	@NonNull private CollectionDataValidatorAssembler dataValidatorAssembler;
	@NonNull private InteceptorFactoryRegistry inteceptorRegistry;
	@NonNull private HookFactoryRegistry hookRegistry;
	@NonNull private OutputFieldFilterResolver fieldFilterResolver;
	
	public UpdateHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		CollectionDataValidator dataValidator = dataValidatorAssembler.assemble(collection);
		ContentProcessingStep processingStep = new ContentProcessingStep(processorMap.get(collection.getName()));
		
		Set<InputInteceptor> inputInteceptors = resolveInputInteceptors(collection);
		Set<OutputInteceptor> outputInteceptors = resolveOutputInteceptors(collection);
		Set<OnUpdate> onUpdates = resolveOnUpdates(collection);
		
		OutputFieldFilter fieldFilter = fieldFilterResolver.resolve(collection);
		
		return new UpdateHandler(
				collection.getName(),
				processingStep,
				inputInteceptors,
				outputInteceptors,
				onUpdates,
				fieldFilter,
				dataValidator,
				repository
				);
	}
	
	private Set<InputInteceptor> resolveInputInteceptors(CollectionScheme collection) {
		return inteceptorRegistry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.FIND))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	private Set<OutputInteceptor> resolveOutputInteceptors(CollectionScheme collection) {
		return inteceptorRegistry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.FIND))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	private Set<OnUpdate> resolveOnUpdates(CollectionScheme collection) {
		return hookRegistry.getOnUpdate()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection)).collect(Collectors.toSet());
	}
	
}
