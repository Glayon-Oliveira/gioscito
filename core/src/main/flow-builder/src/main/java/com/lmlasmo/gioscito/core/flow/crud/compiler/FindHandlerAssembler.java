package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.FindHandler;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnFind;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FindHandlerAssembler {

	@NonNull private InterceptorsResolver interceptorsResolver;
	@NonNull private HooksResolver hooksResolver;
	
	public FindHandlerAssembler(@NonNull GioscitoContext context) {
		this(new InterceptorsResolver(context), new HooksResolver(context));
	}
	
	public FindHandler assemble(CollectionSchema collection, CRUDRepository repository) {
		Set<InputInterceptor> inputInterceptors = interceptorsResolver.resolveInput(collection, CRUDOperationType.FIND);
		Set<OutputInterceptor> outputInterceptors = interceptorsResolver.resolveOutput(collection, CRUDOperationType.DELETE);
		Set<OnFind> onFinds = hooksResolver.resolveOnFind(collection);
		
		return new FindHandler(
				collection.getName(),
				inputInterceptors,
				outputInterceptors,
				onFinds,
				repository
				);
	}
	
}
