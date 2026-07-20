package com.lmlasmo.gioscito.tool;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.crud.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.PrimarySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.publisher.ExecutionMetadata;
import com.lmlasmo.gioscito.publisher.ExecutionPipe;
import com.lmlasmo.gioscito.publisher.SimpleReactiveSingler;
import com.lmlasmo.gioscito.util.ParametizedType;

public final class FlowExecutionTestTool {

	public static Content create(String collection, Map<String, Object> body, CollectionOperationExecutorMap executor) throws Throwable {
		ExecutionMetadata execMetadata = ExecutionMetadata.empty();
		execMetadata.setValue(new Content(body));
		
		execMetadata = ((SimpleReactiveSingler<Content>) 
				executor.get(collection)
				.create(new SimpleReactiveSingler<>(execMetadata))
				)
				.getPipe()
				.apply(execMetadata);
		
		if(execMetadata.getError() != null) {
			throw execMetadata.getError();
	    }else {
	    	return execMetadata.getValue(new ParametizedType<>());
	    }
	}

	public static Content get(String collection, String id, CollectionOperationExecutorMap executor) throws Throwable {
		ExecutionMetadata execMetadata = ExecutionMetadata.empty();
		execMetadata.setValue(id);
		
		execMetadata = ((SimpleReactiveSingler<Content>) 
				executor.get(collection)
				.findById(new SimpleReactiveSingler<>())
				)
				.getPipe()
				.apply(execMetadata);
		
		if(execMetadata.getError() != null) {
			throw execMetadata.getError();
	    }else {
	    	return execMetadata.getValue(new ParametizedType<>());
	    }
	}

	public static List<Content> find(String collection, Map<String, String> queryParams, CollectionOperationExecutorMap executor) throws Throwable {
		InputMetadata metadata = new InputMetadata(queryParams, Map.of());
		
		ExecutionMetadata execMetadata = ExecutionMetadata.empty();
		execMetadata.setInputMetadata(metadata);
		
	    ExecutionPipe pipe = ((SimpleReactiveSingler<List<Content>>) 
	    		executor.get(collection)
	    		.find(new SimpleReactiveSingler<>())
	    		.toSingler()
	    		)
	    		.getPipe();
	    
	    execMetadata = pipe.apply(execMetadata);
	    
	    if(execMetadata.getError() != null) {
	    	throw execMetadata.getError();
	    }else {
	    	return execMetadata.getValue(new ParametizedType<>());
	    }
	}
	
	public static <T> Long update(String collection, Map<String, String> queryParams, UpdateContent update, CollectionOperationExecutorMap executor) throws Throwable {
	    InputMetadata metadata = new InputMetadata(queryParams, Map.of());

	    ExecutionMetadata execMetadata = ExecutionMetadata.empty();
	    execMetadata.setInputMetadata(metadata);
	    execMetadata.setValue(update);

	    execMetadata = ((SimpleReactiveSingler<Long>) 
	    		executor.get(collection)
	            .update(new SimpleReactiveSingler<>())
	            )
	    		.getPipe()
	    		.apply(execMetadata);
	    
	    if(execMetadata.getError() != null) {
	    	throw execMetadata.getError();
	    }else {
	    	return execMetadata.getValue(new ParametizedType<>());
	    }
	}

	public static <T> Content update(String collection, String id, UpdateContent update, CollectionOperationExecutorMap executor) throws Throwable {
		ExecutionMetadata execMetadata = ExecutionMetadata.empty();
		execMetadata.setValue(update);
		
	    execMetadata = ((SimpleReactiveSingler<Content>) 
	    		executor.get(collection)
	    		.updateById(id, new SimpleReactiveSingler<>())
	            )
	    		.getPipe()
	    		.apply(execMetadata);
	    
	    if(execMetadata.getError() != null) {
	    	throw execMetadata.getError();
	    }else {
	    	return execMetadata.getValue(new ParametizedType<>());
	    }
	}
	
	public static Long delete(String collection, Map<String, String> queryParams, CollectionOperationExecutorMap executor) throws Throwable {
		InputMetadata metadata = new InputMetadata(queryParams, Map.of());
		
		ExecutionMetadata execMetadata = ExecutionMetadata.empty();
		execMetadata.setInputMetadata(metadata);
		
		execMetadata = ((SimpleReactiveSingler<Long>) 
	    		executor.get(collection)
	    		.delete(new SimpleReactiveSingler<>())
	            )
	    		.getPipe()
	    		.apply(execMetadata);
		
		if(execMetadata.getError() != null) {
			throw execMetadata.getError();
	    }else {
	    	return execMetadata.getValue(new ParametizedType<>());
	    }
	}

	public static void delete(String collection, String id, CollectionOperationExecutorMap executor) throws Throwable {
		ExecutionMetadata execMetadata = ExecutionMetadata.empty();
		execMetadata.setValue(id);
		
		execMetadata = ((SimpleReactiveSingler<Long>) 
	    		executor.get(collection)
	    		.deleteById(new SimpleReactiveSingler<>())
	            )
	    		.getPipe()
	    		.apply(execMetadata);
		
		if(execMetadata.getError() != null) {
	    	throw execMetadata.getError();
	    }else {
	    	Long count = execMetadata.getValue(new ParametizedType<>());
	    	
	    	if(count == 0) {
	    		throw new RuntimeException("0 deleted collections");
	    	}
	    }
	}
	
	public static UpdateContent buildSetterUpdate(CollectionScheme collection, Class<? extends FieldType> targetType,
			Function<FieldScheme, Object> valueProvider) {

		return buildSetterUpdate(collection, targetType, null, false, valueProvider);
	}
	
	public static UpdateContent buildSetterUpdate(CollectionScheme collection, Class<? extends FieldType> targetType,
			int index, Function<FieldScheme, Object> valueProvider) {

		return buildSetterUpdate(collection, targetType, index, false, valueProvider);
	}
	
	public static UpdateContent buildSetterUpdate(CollectionScheme collection, Class<? extends FieldType> targetType,
			boolean append, Function<FieldScheme, Object> valueProvider) {

		return buildSetterUpdate(collection, targetType, null, append, valueProvider);
	}
	
	private static UpdateContent buildSetterUpdate(CollectionScheme collection, Class<? extends FieldType> targetType,
			Integer index, boolean append, Function<FieldScheme, Object> valueProvider) {

		UpdateContent update = new UpdateContent();
		
		for (FieldScheme field : collection.getFields()) {
			SetterElement element = resolveSetterValue(field, field.getType(), targetType, index, append, valueProvider);
			
			if(element != null) {
				update.getSetter().put(field.getName(), element);
			}
			
		}

		return update;
	}
	
	private static SetterElement resolveSetterValue(FieldScheme field, FieldType currentType, Class<? extends FieldType> targetType,
			Integer index, boolean append, Function<FieldScheme, Object> valueProvider) {
		
		if (targetType.isInstance(currentType) && !(field.getType() instanceof StructType)) {
			return new ValueSetterElement<>(valueProvider.apply(field));
		}

		if (currentType instanceof ArrayType arrayType) {
			SetterElement element = resolveSetterValue(field, arrayType.getSubType(), targetType, index, append, valueProvider);
			
			if(element instanceof PrimarySetterElement primarySetter) {
				if(index != null) {
					return new IndexSetterElement(0, primarySetter);
				}else if(append) {
					return new AppendSetterElement(primarySetter);
				}else {
					return new ArraySetterElement(List.of(primarySetter));
				}
			}

			return null;
		}

		if (currentType instanceof StructType structType) {
			MapSetterElement mapSetter = new MapSetterElement();
			
			boolean empty = true;

			for (FieldScheme subField : structType.getStructScheme().getFields()) {
				SetterElement element = resolveSetterValue(subField, subField.getType(), targetType, index, append, valueProvider);

				if (element != null) {
					mapSetter.put(subField.getName(), element);
					empty = false;
				}
			}

			return !empty ? mapSetter : null;
		}
		
		return null;
	}
	
}
