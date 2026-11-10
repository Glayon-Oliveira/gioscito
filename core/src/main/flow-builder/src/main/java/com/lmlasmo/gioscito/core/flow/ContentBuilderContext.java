package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;

public interface ContentBuilderContext {

	public FieldContentParserFactoryRegistry getFieldContentParserFactoryRegistry();

	public FieldContentValidatorFactoryRegistry getFieldContentValidatorFactoryRegistry();

	public FieldContentTransformerFactoryRegistry getFieldContentTransformerFactoryRegistry();

	public AttributeContentFactoryRegistry getAttributeContentFactoryRegistry();
	
}
