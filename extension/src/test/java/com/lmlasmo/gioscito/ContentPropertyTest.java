package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.SchemeTestTool;

class ContentPropertyTest {

	private SchemeTestTool schemeTestTool = new SchemeTestTool();
	private ContentTestTool contentTestTool = new ContentTestTool();
	
	@Test
	void distinctPropertyTransform() throws IOException {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-distinct.yaml");
		CollectionContentProcessorMap processorMap = contentTestTool.generator().generate(scheme);
		
		for(CollectionScheme collection: scheme.getCollections()) {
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
