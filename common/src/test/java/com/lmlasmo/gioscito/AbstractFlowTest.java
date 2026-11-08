package com.lmlasmo.gioscito;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;

import com.lmlasmo.gioscito.registration.DefaultPropertyCommonModule;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.FlowTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

public class AbstractFlowTest {

	public FlowTestTool flowTestTool = new FlowTestTool();
	public SchemaTestTool schemaTestTool = new SchemaTestTool();
	public ContentTestTool contentTestTool = new ContentTestTool(); 
	
	@BeforeAll
	public void setup() throws IOException {
		schemaTestTool.register();
		flowTestTool.register();
		contentTestTool.register();
		
		DefaultPropertyCommonModule defaultPropertyModule = new DefaultPropertyCommonModule();
		
		defaultPropertyModule.add(schemaTestTool.getFieldParserRegistry());
		defaultPropertyModule.add(schemaTestTool.getValidatorRegistry());
		defaultPropertyModule.add(contentTestTool.getParserRegistry());
		defaultPropertyModule.add(contentTestTool.getValidatorRegistry());
		defaultPropertyModule.add(contentTestTool.getTransformerRegistry());
		defaultPropertyModule.add(DefaultPropertyOptionValidatorRegistry.open());
		defaultPropertyModule.add(DefaultPropertyOptionParserRegistry.open());
		defaultPropertyModule.register();
	}
	
}
