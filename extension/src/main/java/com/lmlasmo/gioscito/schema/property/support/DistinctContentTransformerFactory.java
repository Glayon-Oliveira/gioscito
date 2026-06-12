package com.lmlasmo.gioscito.schema.property.support;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.schema.model.FieldProperty;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.property.DistinctProperty;

public class DistinctContentTransformerFactory implements PropertyContentTransformerFactory {
	
	@Override
	public FieldPropertyContentTransformer create(FieldSchema fieldSchema) {
		return value -> {
			if(value instanceof Collection<?> array) {
				List<Object> distinctList = array.stream()
						.distinct()
						.collect(Collectors.toCollection(ArrayList::new));
				
				return distinctList;
			}
			
			return value;
		};
	}

	@Override
	public boolean supports(FieldProperty property) {
		return property instanceof DistinctProperty distinct && distinct.isActive();
	}
	
	@Override
	public Set<NestedContentOption> nestedOptions() {
		return Set.of(NestedContentOption.ON_ARRAY);
	}

}
