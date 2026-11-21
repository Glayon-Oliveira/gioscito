package com.lmlasmo.gioscito.schema.resource.support;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.data.CRUDOperationType;
import com.lmlasmo.gioscito.core.schema.DataType;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeInput;
import com.lmlasmo.gioscito.core.schema.PipeInput.Body;
import com.lmlasmo.gioscito.core.schema.PipeInput.BodyType;
import com.lmlasmo.gioscito.core.schema.PipeInput.Query;
import com.lmlasmo.gioscito.core.schema.PipeOutput;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputBody;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputType;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformer;
import com.lmlasmo.gioscito.schema.resource.CRUDResourceProperty;
import com.lmlasmo.gioscito.schema.resource.CRUDResourceProperty.Pair;
import com.lmlasmo.gioscito.schema.template.CRUDCreateStep;
import com.lmlasmo.gioscito.schema.template.CRUDDeleteStep;
import com.lmlasmo.gioscito.schema.template.CRUDFindStep;
import com.lmlasmo.gioscito.schema.template.CRUDUpdateStep;

public class CRUDResourceTransformer implements ComponentTransformer {
	
	@Override
	public FullSchema transform(FullSchema schema) {
		Set<PipeSchema> pipes = new LinkedHashSet<>(schema.getPipes());
		
		Set<PipeSchema> crudPipes = schema.getResources()
				.stream()
				.flatMap(r -> r.getProperties().stream())
				.filter(CRUDResourceProperty.class::isInstance)
				.map(CRUDResourceProperty.class::cast)
				.findFirst()
				.map(p -> create(schema, p))
				.orElse(null);
		
		if(crudPipes == null || crudPipes.isEmpty()) {
			return schema;
		}
		
		pipes.addAll(crudPipes);
		
		return new FullSchema(
				schema.getCollections(),
				schema.getStructs(),
				schema.getResources(),
				Collections.unmodifiableSet(pipes)
				);
	}
	
	private Set<PipeSchema> create(FullSchema schema, CRUDResourceProperty property) {
		Set<PipeSchema> pipes = new LinkedHashSet<>();
		
		for(int cc = 0; cc < 2; cc++) {
			for(Entry<CRUDOperationType, Set<Pair>> ey: property.getPairs().entrySet()) {
				for(Pair pair: ey.getValue()) {
					String pipeName = pair.getPipeName();
					
					List<String> command = new ArrayList<>();
					command.add(pair.getCollectionName());
					
					if(cc == 1) {
						pipeName += "_BY_ID";
						command.add("{id}");
					}
					
					PipeInput input = null;
					List<PipeStep> steps = new ArrayList<>();
					String method = null;
					
					switch(ey.getKey()) {
						case CREATE: {
							if(cc == 1) continue;
							
							method = "POST";
							
							input = new PipeInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									null,
									new Body(BodyType.NORMAL),
									Set.of(),
									Set.of());
							
							PipeStepInput stepInput = new PipeStepInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									BodyType.NORMAL);
							
							PipeStepOutput stepOutput = new PipeStepOutput(OutputType.UNI, new OutputBody(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									BodyType.NORMAL));
							
							steps.add(new CRUDCreateStep("CREATE", stepInput, stepOutput));
							break;
						}
						
						case UPDATE: {
							method = "PUT";
							
							Query query = cc == 0
									? new Query(Set.of(), false)
									: null;
							
							input = new PipeInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									query,
									new Body(BodyType.UPDATE),
									Set.of(),
									Set.of());
							
							PipeStepInput stepInput = new PipeStepInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									BodyType.UPDATE);
							
							PipeStepOutput stepOutput = (cc == 0)
									? new PipeStepOutput()
									: new PipeStepOutput(OutputType.UNI, new OutputBody(
											pair.getCollectionName(),
											DataType.COLLECTION_REFERENCE,
											BodyType.NORMAL));
							
							steps.add(new CRUDUpdateStep("UPDATE", cc == 0, cc == 1, cc == 1, stepInput, stepOutput));
							break;
						}
						
						case FIND: {
							method = "GET";
							
							Query query = cc == 0
									? new Query(Set.of(), false)
									: null;
							
							input = new PipeInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									query,
									null,
									Set.of(),
									Set.of());
							
							PipeStepInput stepInput = new PipeStepInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									null);
							
							PipeStepOutput stepOutput = new PipeStepOutput(cc == 1
									? OutputType.UNI
									: OutputType.STREAM,
									new OutputBody(
										pair.getCollectionName(),
										DataType.COLLECTION_REFERENCE,
										BodyType.NORMAL)
									);
							
							steps.add(new CRUDFindStep("FIND", cc == 0, cc == 1, cc == 1, stepInput, stepOutput));
							break;
						}
						
						case DELETE: {
							method = "DELETE";
							
							Query query = cc == 0
									? new Query(Set.of(), false)
									: null;
							
							input = new PipeInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									query,
									null,
									Set.of(),
									Set.of());
							
							PipeStepInput stepInput = new PipeStepInput(
									pair.getCollectionName(),
									DataType.COLLECTION_REFERENCE,
									null);
							
							PipeStepOutput stepOutput = new PipeStepOutput();
							
							steps.add(new CRUDDeleteStep("DELETE", cc == 0, cc == 1, cc == 1, stepInput, stepOutput));
							break;
						}
					}
					
					pipes.add(new PipeSchema(
							pipeName,
							command,
							method,
							input,
							new PipeOutput(),
							List.copyOf(steps)
							));
				}
			}
		}
		
		return pipes;
	}
	
}
