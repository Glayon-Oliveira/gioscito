package com.lmlasmo.gioscito.tool;

import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.flow.data.InMemoryCRUDRepository;
import com.lmlasmo.gioscito.registration.CollectionAttributeCommonModule;
import com.lmlasmo.gioscito.registration.DefaultPropertyCommonModule;
import com.lmlasmo.gioscito.registration.FieldConstraintsCommonModule;
import com.lmlasmo.gioscito.registration.FieldPropertiesCommonModule;
import com.lmlasmo.gioscito.registration.FieldTypesCommonModule;
import com.lmlasmo.gioscito.registration.ResourcePropertiesCommonModule;
import com.lmlasmo.gioscito.registration.TemplateCommonModule;

public abstract class ContextTestTool {
	
	public static final GioscitoContext CONTEXT;
	
	private static final InMemoryCRUDRepository REPOSITORY = new InMemoryCRUDRepository();
	
	static {
		CONTEXT = GioscitoContext
				.configurer(REPOSITORY)
				.withRegistrations(Set.of(
					new FieldTypesCommonModule(),
					new FieldConstraintsCommonModule(),
					new FieldPropertiesCommonModule(),
					new ResourcePropertiesCommonModule(),
					new CollectionAttributeCommonModule(),
					new DefaultPropertyCommonModule(),
					new TemplateCommonModule()
				))
				.configure();
	}
	
	public static void clearRepository() {
		REPOSITORY.clear();
	}
	
}
