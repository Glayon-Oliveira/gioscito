package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.DeleteHandler;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteHandlerAssembler {

	@NonNull private InteceptorsResolver inteceptorsResolver;
	@NonNull private HooksResolver hooksResolver;
	
	public DeleteHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		Set<InputInteceptor> inputInteceptors = inteceptorsResolver.resolveInput(collection, CRUDOperationType.DELETE);
		Set<OutputInteceptor> outputInteceptors = inteceptorsResolver.resolveOutput(collection, CRUDOperationType.DELETE);
		Set<OnDelete> onDeletes = hooksResolver.resolveOnDelete(collection);
		
		return new DeleteHandler(
				collection.getName(),
				inputInteceptors,
				outputInteceptors,
				onDeletes,
				repository
				);
	}
	
}
