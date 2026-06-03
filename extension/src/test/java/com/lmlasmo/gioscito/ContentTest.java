package com.lmlasmo.gioscito;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.tool.ContentProcessorTestTool;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.SchemeTestTool;

class ContentTest {
	
	private SchemeTestTool schemeTestTool = new SchemeTestTool();
	private ContentTestTool contentTestTool = new ContentTestTool();
	
	@Test
	void input() throws IOException {
		Map<String, Object> user = Map.of(
			    "id", UUID.randomUUID(),
			    "username", "joao123",
			    "age", 25,
			    "balance", new BigDecimal("1500.50"),
			    "role", "user",

			    "profile", Map.of(
			        "bio", "Desenvolvedor Java",
			        "active", true
			    )
			);

			Map<String, Object> post = Map.of(
			    "id", UUID.randomUUID(),
			    "title", "Meu primeiro post",

			    "comments", List.of(
			        Map.of(
			            "message", "Muito bom!",
			            "likes", 10
			        ),

			        Map.of(
			            "message", "Parabéns pelo post",
			            "likes", 1000
			        )
			    )
			);
		
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/test-scheme.yaml");
		
		CollectionContentProcessorMap processorMap = contentTestTool.generator().generate(scheme);
		
		for(CollectionScheme collection: scheme.getCollections()) {
			Map<String, Object> content = (collection.getName().equals("users")) ? user : post;
			
			ContentProcessorTestTool.process(processorMap, collection, content);
		}
	}
	
}
