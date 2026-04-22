package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.flow.crud.CreateHandler;
import com.lmlasmo.gioscito.core.flow.crud.DeleteHandler;
import com.lmlasmo.gioscito.core.flow.crud.FindHandler;
import com.lmlasmo.gioscito.core.flow.crud.UpdateHandler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.CreateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.DeleteHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.FindHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.crud.compiler.UpdateHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionOperationHandlerAssembler {
	
	@NonNull private CreateHandlerAssembler createAssembler;
	@NonNull private FindHandlerAssembler findAssembler;
	@NonNull private UpdateHandlerAssembler updateAssembler;
	@NonNull private DeleteHandlerAssembler deleteAssembler;
	
	public CollectionOperationHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		CreateHandler create = createAssembler.assemble(collection, repository);
		FindHandler find = findAssembler.assemble(collection, repository);
		UpdateHandler update = updateAssembler.assemble(collection, repository);
		DeleteHandler delete = deleteAssembler.assemble(collection, repository);
		
		return new CollectionOperationHandler(
				create, update, delete, find
				);
	}
	
}
