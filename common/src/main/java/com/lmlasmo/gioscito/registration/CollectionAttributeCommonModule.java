package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.AttributeContentRegistration;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.FilterRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;

@AutoService({
	AttributeContentRegistration.class,
	FilterRegistration.class
})
public class CollectionAttributeCommonModule extends AbstractRegistration implements AttributeContentRegistration,
	FilterRegistration {
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				AttributeContentRegistration.super.requires(),
				FilterRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(AttributeContentFactoryRegistry.class, this::register);
		getAndExecute(FilterFactoryRegistry.class, r -> register(r, repository));
	}
	
	protected void register(AttributeContentFactoryRegistry registry) {}
	
	protected void register(FilterFactoryRegistry registry, CRUDRepository repository) {}

}
