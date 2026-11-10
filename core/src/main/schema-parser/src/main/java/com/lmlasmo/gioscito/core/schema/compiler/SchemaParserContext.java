package com.lmlasmo.gioscito.core.schema.compiler;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;

public interface SchemaParserContext {

    public FieldParserRegistry getFieldParserRegistry();

    public ResourceComponentParserRegistry getResourceParserRegistry();

    public ComponentValidatorRegistry getComponentValidatorRegistry();

    public ComponentTransformerRegistry getComponentTransformerRegistry();

}
