package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FullSchemeValidationException;
import com.lmlasmo.gioscito.tool.SchemeTestTool;

class SchemeTest {
	
	private SchemeTestTool schemeTestTool = new SchemeTestTool();

	@Test
	void loadSchemeFromStreamWithSuccess() throws IOException {
		assertDoesNotThrow(() -> schemeTestTool.loadScheme("/scheme/test-scheme.yaml"));
	}
	
	@Test
	void loadSchemeFromStreamWithFailedValidation() throws IOException {
		assertThrows(FullSchemeValidationException.class, () -> schemeTestTool.loadScheme("/scheme/test-invalid-validation-scheme.yaml"));
	}
	
	@Test
	void loadSchemeFromFileWithSuccess() throws IOException {
		assertDoesNotThrow(() -> schemeTestTool.loadSchemeFromFile("/scheme/test-scheme.yaml"));
	}
	
	@Test
	void loadSchemeFromFileWithFailedValidation() throws IOException {
		assertThrows(FullSchemeValidationException.class, () -> schemeTestTool.loadSchemeFromFile("/scheme/test-invalid-validation-scheme.yaml"));
	}
	
}
