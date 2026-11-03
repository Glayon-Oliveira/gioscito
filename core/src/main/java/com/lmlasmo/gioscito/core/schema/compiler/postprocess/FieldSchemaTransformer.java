package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.model.StructSchema;

public interface FieldSchemaTransformer extends ComponentTransformer {
	
	public FieldSchema transform(FullSchema schema, FieldSchema fieldSchema);
	
	@Override
	default FullSchema transform(FullSchema schema) {
		UnaryOperator<Set<FieldSchema>> transformFields = (fs) -> {
			return fs.stream()
					.map(f -> transform(schema, f))
					.collect(Collectors.toUnmodifiableSet());
		};
		
		Set<CollectionSchema> collections = schema.getCollections()
			.stream()
			.map(c -> 
				 new CollectionSchema(c.getName(), transformFields.apply(c.getFields()), c.getAttributes())
			)
			.collect(Collectors.toUnmodifiableSet());
		
		Set<StructSchema> structs = schema.getStructs()
				.stream()
				.map(st ->
					new StructSchema(st.getName(), transformFields.apply(st.getFields()))
				)
				.collect(Collectors.toUnmodifiableSet());
		
		return new FullSchema(collections, structs, schema.getResources());
	}
	
}
