package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.DeleteHandler;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteHandlerAssembler {

	@NonNull private InterceptorsResolver interceptorsResolver;
	@NonNull private HooksResolver hooksResolver;
	
	public DeleteHandlerAssembler(@NonNull GioscitoContext context) {
		this(new InterceptorsResolver(context), new HooksResolver(context));
	}
	
	public DeleteHandler assemble(CollectionSchema collection, CRUDRepository repository) {
		Set<InputInterceptor> inputInterceptors = interceptorsResolver.resolveInput(collection, CRUDOperationType.DELETE);
		Set<OutputInterceptor> outputInterceptors = interceptorsResolver.resolveOutput(collection, CRUDOperationType.DELETE);
		Set<OnDelete> onDeletes = hooksResolver.resolveOnDelete(collection);
		
		return new DeleteHandler(
				collection.getName(),
				inputInterceptors,
				outputInterceptors,
				onDeletes,
				repository
				);
	}
	
}
