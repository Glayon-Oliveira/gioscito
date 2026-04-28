package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.DeleteHandler;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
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
	@NonNull private HookFactoryRegistry hookRegistry;
	
	public DeleteHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		Set<InputInteceptor> inputInteceptors = resolveInputInteceptors(collection);
		Set<OutputInteceptor> outputInteceptors = resolveOutputInteceptors(collection);
		Set<OnDelete> onDeletes = resolveOnDeletes(collection);
		
		return new DeleteHandler(
				collection.getName(),
				inputInteceptors,
				outputInteceptors,
				onDeletes,
				repository
				);
	}
	
	private Set<InputInteceptor> resolveInputInteceptors(CollectionScheme collection) {
		return inteceptorRegistry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.DELETE))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	private Set<OutputInteceptor> resolveOutputInteceptors(CollectionScheme collection) {
		return inteceptorRegistry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.DELETE))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	private Set<OnDelete> resolveOnDeletes(CollectionScheme collection) {
		return hookRegistry.getOnDelete()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection)).collect(Collectors.toSet());
	}
	
}
