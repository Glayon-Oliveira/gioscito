package com.lmlasmo.gioscito.core.flow;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.compiler.ContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssembler;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.flow.filter.FilterChainAssembler;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeInput;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PipeExecutorAssembler {
	
	@NonNull private ContentProcessorGenerator processorGenerator;
	@NonNull private CollectionDataValidatorAssembler dataValidatorAssembler;
	@NonNull private FilterChainAssembler filterChainAssembler;
	@NonNull private InterceptorsResolver interceptorsResolver;
	@NonNull private PipeStepChainResolver stepChainResolver;
	@NonNull private PsQueryProducerAssembler queryProducerAssembler;
	
	public PipeExecutorAssembler(@NonNull GioscitoContext context) {
		this(
			new ContentProcessorGenerator(context),
			new CollectionDataValidatorAssembler(context),
			new FilterChainAssembler(context),
			new InterceptorsResolver(context),
			new PipeStepChainResolver(context),
			new PsQueryProducerAssembler(context)
		);
	}
	
	public PipeExecutorMap assembler(FullSchema schema) {
		Set<PipeExecutor> executors = schema.getPipes()
				.stream()
				.map(p -> assembler(schema, p))
				.collect(Collectors.toSet());
		
		return new PipeExecutorMap(executors);
	}
	
	public PipeExecutor assembler(FullSchema schema, PipeSchema pipe) {
		PipeInput input = pipe.getInput();
		
		StructSchema struct = input.isDefined()
				? extract(schema, pipe.getInput().getDataReference())
				: null;
		
		return new PipeExecutor(
				pipe.getName(),
				pipe,
				stepChainResolver.resolve(schema, pipe),
				input.isDefined()
					? processorGenerator.generate(struct)
					: null,
				filterChainAssembler.assemble(pipe),
				interceptorsResolver.resolveInput(schema, pipe, false),
				input.isDefined() && input.getQuery() != null
					? queryProducerAssembler.assemble(struct, input.getQuery().getIgnoredFields())
					: null
				);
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
