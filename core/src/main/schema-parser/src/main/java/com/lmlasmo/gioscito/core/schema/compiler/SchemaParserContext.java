package com.lmlasmo.gioscito.core.schema.compiler;

import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;

public interface SchemaParserContext {

    public FieldParserRegistry getFieldParserRegistry();

    public ResourceComponentParserRegistry getResourceParserRegistry();
    
    public StepTemplateRegistry getStepTemplateRegistry();

    public ComponentValidatorRegistry getComponentValidatorRegistry();

    public ComponentTransformerRegistry getComponentTransformerRegistry();
    
    public DefaultPropertyOptionParserRegistry getDefaultPropertyOptionParserRegistry();
	
	public DefaultPropertyOptionValidatorRegistry getDefaultPropertyOptionValidatorRegistry();

}
