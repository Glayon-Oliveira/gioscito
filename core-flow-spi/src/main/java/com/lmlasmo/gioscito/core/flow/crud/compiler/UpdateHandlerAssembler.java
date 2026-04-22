package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.UpdateHandler;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilter;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilterResolver;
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
	@NonNull private OutputFieldFilterResolver fieldFilterResolver;
	
	public UpdateHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		CollectionDataValidator dataValidator = dataValidatorAssembler.assemble(collection);
		ContentProcessingStep processingStep = new ContentProcessingStep(processorMap.get(collection.getName()));
		
		Set<InputInteceptor> inputInteceptors = inteceptorRegistry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.UPDATE))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
		
		Set<OutputInteceptor> outputInteceptors = inteceptorRegistry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.UPDATE))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
		
		OutputFieldFilter fieldFilter = fieldFilterResolver.resolve(collection);
		
		return new UpdateHandler(
				collection.getName(),
				processingStep,
				inputInteceptors,
				outputInteceptors,
				fieldFilter,
				dataValidator,
				repository
				);
	}
	
}
