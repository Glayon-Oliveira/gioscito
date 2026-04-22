package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.FindHandler;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilter;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilterResolver;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InteceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FindHandlerAssembler {

	@NonNull private InteceptorFactoryRegistry inteceptorRegistry;
	@NonNull private OutputFieldFilterResolver fieldFilterResolver;
	
	public FindHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		Set<InputInteceptor> inputInteceptors = inteceptorRegistry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.FIND))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
		
		Set<OutputInteceptor> outputInteceptors = inteceptorRegistry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.FIND))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
		
		OutputFieldFilter fieldFilter = fieldFilterResolver.resolve(collection);
				
		return new FindHandler(
				collection.getName(),
				inputInteceptors,
				outputInteceptors,
				fieldFilter,
				repository
				);
	}
	
}
