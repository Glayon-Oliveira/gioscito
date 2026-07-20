package com.lmlasmo.gioscito;

import java.io.IOException;

import org.junit.jupiter.api.BeforeAll;

import com.lmlasmo.gioscito.registration.FlowDefaultPropertyModule;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.FlowTestTool;
import com.lmlasmo.gioscito.tool.SchemeTestTool;

public class AbstractFlowTest {

	public FlowTestTool flowTestTool = new FlowTestTool();
	public SchemeTestTool schemeTestTool = new SchemeTestTool();
	public ContentTestTool contentTestTool = new ContentTestTool(); 
	
	@BeforeAll
	public void setup() throws IOException {
		schemeTestTool.register();
		flowTestTool.register();
		contentTestTool.register();
		
		FlowDefaultPropertyModule defaultPropertyModule = new FlowDefaultPropertyModule();
		
		defaultPropertyModule.add(schemeTestTool.getFieldParserRegistry());
		defaultPropertyModule.add(schemeTestTool.getValidatorRegistry());
		defaultPropertyModule.add(contentTestTool.getParserRegistry());
		defaultPropertyModule.add(contentTestTool.getValidatorRegistry());
		defaultPropertyModule.add(contentTestTool.getTransformerRegistry());
		defaultPropertyModule.add(DefaultPropertyOptionValidatorRegistry.open());
		defaultPropertyModule.add(DefaultPropertyOptionParserRegistry.open());
		defaultPropertyModule.register();
	}
	
}
