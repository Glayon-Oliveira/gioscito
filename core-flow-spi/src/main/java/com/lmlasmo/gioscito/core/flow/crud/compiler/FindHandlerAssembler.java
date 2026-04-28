package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.FindHandler;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnFind;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FindHandlerAssembler {

	@NonNull private InteceptorsResolver inteceptorsResolver;
	@NonNull private HooksResolver hooksResolver;
	
	public FindHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		Set<InputInteceptor> inputInteceptors = inteceptorsResolver.resolveInput(collection, CRUDOperationType.FIND);
		Set<OutputInteceptor> outputInteceptors = inteceptorsResolver.resolveOutput(collection, CRUDOperationType.DELETE);
		Set<OnFind> onFinds = hooksResolver.resolveOnFind(collection);
		
		return new FindHandler(
				collection.getName(),
				inputInteceptors,
				outputInteceptors,
				onFinds,
				repository
				);
	}
	
}
