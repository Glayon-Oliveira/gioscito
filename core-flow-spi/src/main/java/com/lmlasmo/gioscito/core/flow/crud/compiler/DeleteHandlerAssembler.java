package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.DeleteHandler;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteHandlerAssembler {

	@NonNull private InteceptorFactoryRegistry inteceptorRegistry;
	
	public DeleteHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		Set<InputInteceptor> inputInteceptors = inteceptorRegistry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.DELETE))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
		
		Set<OutputInteceptor> outputInteceptors = inteceptorRegistry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.DELETE))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
		
		return new DeleteHandler(
				collection.getName(),
				inputInteceptors,
				outputInteceptors,
				repository
				);
	}
	
}
