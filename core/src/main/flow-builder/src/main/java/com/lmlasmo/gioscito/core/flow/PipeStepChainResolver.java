package com.lmlasmo.gioscito.core.flow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateElement;
import com.lmlasmo.gioscito.core.schema.DataType;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.core.schema.PipeStepInput;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.util.ContentHelper;
import com.lmlasmo.gioscito.core.util.ContentHelper.SetterOperator;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PipeStepChainResolver {
	
	@NonNull private PipeStepExecutorResolver resolver;
	@NonNull private InterceptorsResolver interceptorsResolver;
	
	public PipeStepChainResolver(@NonNull GioscitoContext context) {
		this(
			new PipeStepExecutorResolver(context),
			new InterceptorsResolver(context)
		);
	}

	public PipeStepChain resolve(FullSchema schema, PipeSchema pipe) {
		List<PipeStep> steps = pipe.getSteps();
		
		List<PipeStepExecutor> executors = new ArrayList<>();
		Map<String, Set<InputInterceptor>> inputInterceptors = new HashMap<>();
		Map<String, Set<OutputInterceptor>> outputInterceptors = new HashMap<>();
		Map<String, ContentBinding> bindings = new HashMap<>();
		
		if(steps.size() > 0) {
			PipeStep firstStep = steps.get(0);
			
			if(pipe.getInput().isDefined() && firstStep.getInput().dataReferenceIsDefined()) {
				StructSchema from = extract(schema, pipe.getInput().getType(), pipe.getInput().getDataReference());
				StructSchema to = extract(schema, firstStep.getInput().getDataType(), firstStep.getInput().getDataReference());
				
				bindings.put(firstStep.getName(), bind(from, to, firstStep.getInput().getBinding()));
			}else {
				bindings.put(firstStep.getName(), c -> c);
			}
			
			inputInterceptors.put(firstStep.getName(), interceptorsResolver.resolveInput(schema, firstStep, false));
			outputInterceptors.put(firstStep.getName(), interceptorsResolver.resolveOutput(schema, firstStep));
			
			executors.add(resolver.resolve(firstStep));
		}
		
		PipeStep lastWithBody = null;
		
		for(int cc = 0; cc < steps.size()-1; cc++) {
			PipeStep current = steps.get(cc);
			PipeStep next = steps.get(cc+1);
			
			PipeStepOutput output = current.getOutput();
			PipeStepInput input = next.getInput();
			
			if(output.getOutputBody() != null) {
				lastWithBody = current;
			}
			
			if(output.isSameBody() && lastWithBody != null) {
				output = lastWithBody.getOutput();
			}
			
			if(!input.dataReferenceIsDefined()) {
				bindings.put(next.getName(), c -> c);
			}else if(output != null && output.getOutputBody() != null) {
				StructSchema from = extract(schema, output.getOutputBody().getDataType(), output.getOutputBody().getDataReference());
				StructSchema to = extract(schema, input.getDataType(), input.getDataReference());
				
				bindings.put(next.getName(), bind(from, to, next.getInput().getBinding()));
			}else if(lastWithBody == null) {
				StructSchema from = extract(schema, pipe.getInput().getType(), pipe.getInput().getDataReference());
				StructSchema to = extract(schema, input.getDataType(), input.getDataReference());
				
				bindings.put(next.getName(), bind(from, to, input.getBinding()));
			}
			
			inputInterceptors.put(next.getName(), interceptorsResolver.resolveInput(schema, current, false));
			outputInterceptors.put(next.getName(), interceptorsResolver.resolveOutput(schema, current));
			executors.add(resolver.resolve(next));
		}
		
		return new PipeStepChain(executors, bindings, inputInterceptors, outputInterceptors);
	}
	
	private ContentBinding bind(StructSchema from, StructSchema to, Map<String, String> bindings) {
		return definition -> {
			if(definition instanceof Content content) {
				Content result = new Content(Map.of());
				
				List<String> extracted = extract(to);
				
				for(Entry<String, String> ey: bindings.entrySet()) {
					extracted.remove(ey.getKey());
					
					Object value = ContentHelper.extract(content, List.of(ey.getKey().split("\\.")));
					
					SetterOperator operator = new SetterOperator((full, parent, path, currentValue) -> {
						return value;
					});
					
					operator.setAutoCreateField(true);
					operator.setAutoCreateStruct(true);
					
					result = ContentHelper.onField(result, List.of(ey.getValue().split("\\.")), operator);
				}
				
				for(String key: extracted) {
					List<String> parts = List.of(key.split("\\."));
					
					Object value = ContentHelper.extract(content, parts);
					
					SetterOperator operator = new SetterOperator((full, parent, path, currentValue) -> {
						return value;
					});
					
					operator.setAutoCreateField(true);
					operator.setAutoCreateStruct(true);
					
					result = ContentHelper.onField(result, parts, operator);
				}
				
				return result;
			}else {
				UpdateContent update = (UpdateContent) definition;
				UpdateContent result = new UpdateContent();
				
				List<String> extracted = extract(to);
				
				for(Entry<String, String> ey: bindings.entrySet()) {
					extracted.remove(ey.getValue());
					
					UpdateElement<?> element = update.get(ey.getKey());
					
					if(element instanceof SetterElement setter) {
						result.getSetter().put(ey.getKey(), setter);
					}else if(element != null){
						result.getUnsetter().put(ey.getKey(), (UnsetterElement) element);
					}
				}
				
				for(String key: extracted) {
					UpdateElement<?> element = update.get(key);
					
					if(element instanceof SetterElement setter) {
						result.getSetter().put(key, setter);
					}else if(element != null) {
						result.getUnsetter().put(key, (UnsetterElement) element);
					}
				}
				
				return result;
			}
		};
	}
	
	private StructSchema extract(FullSchema schema, DataType type, String name) {
		Set<? extends StructSchema> structs = (type == DataType.COLLECTION_REFERENCE)
				? schema.getCollections()
				: schema.getStructs();
		
		return	structs.stream()
				.filter(s -> s.getName().equals(name))
				.findFirst()
				.get();
	}
	
	private List<String> extract(StructSchema to) {
		List<String> list = new ArrayList<>();
		
		for(FieldSchema field: to.getFields()) {
			if(field.getType() instanceof StructType structType) {
				String prefix = field.getName() + ".";
						
				extract(structType.getStructSchema())
				.stream()
				.map(prefix::concat)
				.forEach(list::add);
			}
			
			list.add(field.getName());
		}
		
		return list;
	}
	
}
