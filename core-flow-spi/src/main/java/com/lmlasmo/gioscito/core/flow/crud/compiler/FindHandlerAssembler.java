package com.lmlasmo.gioscito.core.flow.crud.compiler;

import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.FindHandler;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilter;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilterResolver;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnFind;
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
	@NonNull private HookFactoryRegistry hookRegistry;
	@NonNull private OutputFieldFilterResolver fieldFilterResolver;
	
	public FindHandler assemble(CollectionScheme collection, CRUDRepository repository) {
		Set<InputInteceptor> inputInteceptors = resolveInputInteceptors(collection);
		Set<OutputInteceptor> outputInteceptors = resolveOutputInteceptors(collection);
		Set<OnFind> onFinds = resolveOnFinds(collection);
		
		OutputFieldFilter fieldFilter = fieldFilterResolver.resolve(collection);
				
		return new FindHandler(
				collection.getName(),
				inputInteceptors,
				outputInteceptors,
				onFinds,
				fieldFilter,
				repository
				);
	}
	
	private Set<InputInteceptor> resolveInputInteceptors(CollectionScheme collection) {
		return inteceptorRegistry.getInputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.FIND))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	private Set<OutputInteceptor> resolveOutputInteceptors(CollectionScheme collection) {
		return inteceptorRegistry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(collection, CRUDOperationType.FIND))
				.map(f -> f.create(collection))
				.collect(Collectors.toSet());
	}
	
	private Set<OnFind> resolveOnFinds(CollectionScheme collection) {
		return hookRegistry.getOnFind()
				.stream()
				.filter(f -> f.supports(collection))
				.map(f -> f.create(collection)).collect(Collectors.toSet());
	}
	
}
