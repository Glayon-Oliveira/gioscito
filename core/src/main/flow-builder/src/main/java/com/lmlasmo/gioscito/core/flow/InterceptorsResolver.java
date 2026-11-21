package com.lmlasmo.gioscito.core.flow;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.data.CRUDInterceptorFactory;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.StructSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class InterceptorsResolver {

	@NonNull private InterceptorFactoryRegistry registry;
	
	public InterceptorsResolver(@NonNull GioscitoContext context) {
		this.registry = context.getInterceptorFactoryRegistry();
	}
	
	public Set<InputInterceptor> resolveInput(FullSchema schema, PipeSchema pipe, boolean isCrud) {
		if(!pipe.getInput().isDefined()) {
			return Set.of();
		}
		
		StructSchema struct = extract(schema, pipe.getInput().getDataReference());
		
		return registry.getInputFactories()
				.stream()
				.filter(f -> {
					boolean onlyCrud = false;
					
					if(!isCrud && f.getClass().isAnnotationPresent(CRUDInterceptorFactory.class)) {
						onlyCrud = f.getClass().getAnnotation(CRUDInterceptorFactory.class).onlyCRUD();
					}
					
					return f.supports(struct, pipe) && !onlyCrud;
				})
				.map(f -> f.create(extract(schema, pipe.getInput().getDataReference()), pipe))
				.collect(Collectors.toSet());
	}
	
	public Set<InputInterceptor> resolveInput(FullSchema schema, PipeStep step, boolean isCrud) {
		if(!step.getInput().dataReferenceIsDefined()) {
			return Set.of();
		}
		
		StructSchema struct = extract(schema, step.getInput().getDataReference());
		
		return registry.getInputFactories()
				.stream()
				.filter(f -> {
					boolean onlyCrud = false;
					
					if(!isCrud && f.getClass().isAnnotationPresent(CRUDInterceptorFactory.class)) {
						onlyCrud = f.getClass().getAnnotation(CRUDInterceptorFactory.class).onlyCRUD();
					}
					
					return f.supports(struct, step) && !onlyCrud;
				})
				.map(f -> f.create(struct, step))
				.collect(Collectors.toSet());
	}
	
	public Set<OutputInterceptor> resolveOutput(FullSchema schema, PipeStep step) {
		if(step.getOutput().getOutputBody() == null) {
			return Set.of();
		}
		
		StructSchema struct = extract(schema, step.getOutput().getOutputBody().getDataReference());
		
		return registry.getOutputFactories()
				.stream()
				.filter(f -> f.supports(struct, step))
				.map(f -> f.create(struct, step))
				.collect(Collectors.toSet());
	}
	
	private StructSchema extract(FullSchema schema, String name) {
		return	Stream.concat(
				schema.getCollections().stream(),
				schema.getStructs().stream()
				)
				.filter(s -> s.getName().equals(name))
				.findFirst()
				.get();
	}
	
}
