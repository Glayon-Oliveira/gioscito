package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.CreateHandler;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnCreate;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateHandlerAssembler {
	
	@NonNull private CollectionContentProcessorGenerator processorGenerator;
	@NonNull private CollectionDataValidatorAssembler dataValidatorAssembler;
	@NonNull private InterceptorsResolver interceptorsResolver;
	@NonNull private HooksResolver hooksResolver;
	
	public CreateHandlerAssembler(@NonNull GioscitoContext context) {
		this(
			new CollectionContentProcessorGenerator(context),
			new CollectionDataValidatorAssembler(context),
			new InterceptorsResolver(context),
			new HooksResolver(context)
		);
	}
	
	public CreateHandler assemble(CollectionSchema collection, CRUDRepository repository) {
		CollectionDataValidator dataValidator = dataValidatorAssembler.assemble(collection);
		CollectionContentProcessor contentProcessor = processorGenerator.generate(collection);
		
		Set<InputInterceptor> inputInterceptors = interceptorsResolver.resolveInput(collection, CRUDOperationType.CREATE);
		Set<OutputInterceptor> outputInterceptors = interceptorsResolver.resolveOutput(collection, CRUDOperationType.CREATE);
		Set<OnCreate> onCreates = hooksResolver.resolveOnCreate(collection);

		return new CreateHandler(
				collection.getName(),
				contentProcessor,
				inputInterceptors,
				outputInterceptors,
				onCreates,
				dataValidator,
				repository
				);
	}
	
}
