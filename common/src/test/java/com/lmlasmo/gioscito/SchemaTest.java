package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FullSchemaValidationException;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

class SchemaTest {
	
	private SchemaTestTool schemaTestTool = new SchemaTestTool();

	@Test
	void loadSchemaFromStreamWithSuccess() throws IOException {
		assertDoesNotThrow(() -> schemaTestTool.loadSchema("/schema/test-schema.yaml"));
	}
	
	@Test
	void loadSchemaFromStreamWithFailedValidation() throws IOException {
		assertThrows(FullSchemaValidationException.class, () -> schemaTestTool.loadSchema("/schema/test-invalid-validation-schema.yaml"));
	}
	
	@Test
	void loadSchemaFromFileWithSuccess() throws IOException {
		assertDoesNotThrow(() -> schemaTestTool.loadSchemaFromFile("/schema/test-schema.yaml"));
	}
	
	@Test
	void loadSchemaFromFileWithFailedValidation() throws IOException {
		assertThrows(FullSchemaValidationException.class, () -> schemaTestTool.loadSchemaFromFile("/schema/test-invalid-validation-schema.yaml"));
	}
	
}
