package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.CreateHandler;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnCreate;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateHandlerAssembler {
	
	@NonNull private CollectionContentProcessorMap processorMap;
	@NonNull private CollectionDataValidatorAssembler dataValidatorAssembler;
	@NonNull private InterceptorsResolver interceptorsResolver;
	@NonNull private HooksResolver hooksResolver;
	
	public CreateHandler assemble(CollectionSchema collection, CRUDRepository repository) {
		CollectionDataValidator dataValidator = dataValidatorAssembler.assemble(collection);
		ContentProcessingStep processingStep = new ContentProcessingStep(processorMap.get(collection.getName()));
		
		Set<InputInterceptor> inputInterceptors = interceptorsResolver.resolveInput(collection, CRUDOperationType.CREATE);
		Set<OutputInterceptor> outputInterceptors = interceptorsResolver.resolveOutput(collection, CRUDOperationType.CREATE);
		Set<OnCreate> onCreates = hooksResolver.resolveOnCreate(collection);

		return new CreateHandler(
				collection.getName(),
				processingStep,
				inputInterceptors,
				outputInterceptors,
				onCreates,
				dataValidator,
				repository
				);
	}
	
}
