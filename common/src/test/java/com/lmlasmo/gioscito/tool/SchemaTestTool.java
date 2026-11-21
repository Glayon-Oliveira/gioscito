package com.lmlasmo.gioscito.tool;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Random;

import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGenerator;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaLoader;
import com.lmlasmo.gioscito.schema.compiler.YAMLSchemaLoader;

import lombok.Getter;

@Getter
public final class SchemaTestTool {
	
	public static SchemaGenerator generator(SchemaLoader loader) {
		return new SchemaGenerator(loader, ContextTestTool.CONTEXT);
	}
	
	public static SchemaLoader yaml() {
		return new YAMLSchemaLoader();
	}
	
	public static FullSchema loadSchema(String resource) throws IOException {
		try(InputStream input = SchemaTestTool.class.getResourceAsStream(resource)) {
			return generator(yaml()).generate(input);
		}
	}
	
	public static FullSchema loadSchemaFromFile(String resource) throws IOException {
		InputStream input = SchemaTestTool.class.getResourceAsStream(resource);
		
		File file = File.createTempFile("target/test/schema", new Random().nextInt()+".yaml");
		file.deleteOnExit();

		try (FileOutputStream output = new FileOutputStream(file)) {
			input.transferTo(output);
		}

		return generator(yaml()).generate(file);
	}
}
