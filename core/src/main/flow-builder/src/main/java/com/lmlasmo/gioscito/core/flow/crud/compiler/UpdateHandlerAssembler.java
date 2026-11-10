package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.ContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.compiler.ContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.UpdateHandler;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnUpdate;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateHandlerAssembler {

	@NonNull private ContentProcessorGenerator processorGenerator;
	@NonNull private CollectionDataValidatorAssembler dataValidatorAssembler;
	@NonNull private InterceptorsResolver interceptorsResolver;
	@NonNull private HooksResolver hooksResolver;
	
	public UpdateHandlerAssembler(@NonNull GioscitoContext context) {
		this(
				new ContentProcessorGenerator(context),
			new CollectionDataValidatorAssembler(context),
			new InterceptorsResolver(context),
			new HooksResolver(context)
		);
	}
	
	public UpdateHandler assemble(CollectionSchema collection, CRUDRepository repository) {
		CollectionDataValidator dataValidator = dataValidatorAssembler.assemble(collection);
		ContentProcessor contentProcessor = processorGenerator.generate(collection);
		
		Set<InputInterceptor> inputInterceptors = interceptorsResolver.resolveInput(collection, CRUDOperationType.UPDATE);
		Set<OutputInterceptor> outputInterceptors = interceptorsResolver.resolveOutput(collection, CRUDOperationType.UPDATE);
		Set<OnUpdate> onUpdates = hooksResolver.resolveOnUpdate(collection);
		
		return new UpdateHandler(
				collection.getName(),
				contentProcessor,
				inputInterceptors,
				outputInterceptors,
				onUpdates,
				dataValidator,
				repository
				);
	}
	
}
