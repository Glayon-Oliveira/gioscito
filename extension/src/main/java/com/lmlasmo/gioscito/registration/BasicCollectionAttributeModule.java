package com.lmlasmo.gioscito.registration;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.AttributeContentRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;

@AutoService(AttributeContentRegistration.class)
public class BasicCollectionAttributeModule extends AbstractRegistration implements AttributeContentRegistration {
	
	@Override
	public void register() {
		getAndExecute(AttributeContentFactoryRegistry.class, this::register);
	}
	
	protected void register(AttributeContentFactoryRegistry registry) {}

}
