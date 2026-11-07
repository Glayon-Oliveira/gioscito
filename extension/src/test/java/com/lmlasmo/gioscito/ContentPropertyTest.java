package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

class ContentPropertyTest {

	private SchemaTestTool schemaTestTool = new SchemaTestTool();
	private ContentTestTool contentTestTool = new ContentTestTool();
	
	@Test
	void distinctPropertyTransform() throws IOException {
		FullSchema schema = schemaTestTool.loadSchema("/schema/property/test-distinct.yaml");
		CollectionContentProcessorMap processorMap = contentTestTool.generator().generate(schema);
		
		for(CollectionSchema collection: schema.getCollections()) {
			CollectionContentProcessor processor = processorMap.get(collection.getName());
			
			Map<String, Object> content = ContentTestTool.buildContent(
					collection,
					ArrayType.class,
					field -> {
							List<String> list = new ArrayList<>();
							
							list.add("1");
							list.add("1");
							list.add("2");
							
							return list;
						}
					);
			
			content = processor.process(new Content(content)).toMap();
			
			Collection<?> array = content.values()
					.stream()
					.filter(Collection.class::isInstance)
					.map(Collection.class::cast)
					.findFirst()
					.get();
			
			assertEquals(2, array.size());
		}
	}
	
}
