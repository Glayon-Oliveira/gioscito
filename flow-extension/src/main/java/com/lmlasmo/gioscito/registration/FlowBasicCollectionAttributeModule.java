package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.google.auto.service.AutoService;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.AttributeContentRegistration;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.registration.FilterRegistration;

@AutoService({
	AttributeContentRegistration.class,
	FilterRegistration.class
})
public class FlowBasicCollectionAttributeModule extends BasicCollectionAttributeModule implements FilterRegistration {
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				super.requires(),
				FilterRegistration.super.requires()
				);
	}
	
	@Override
	public void register() {
		super.register();
		
		CRUDRepository repository = get(CRUDRepository.class);
		
		getAndExecute(FilterFactoryRegistry.class, r -> register(r, repository));
	}
	
	@Override
	protected void register(AttributeContentFactoryRegistry registry) {
		super.register(registry);
	}
	
	protected void register(FilterFactoryRegistry registry, CRUDRepository repository) {}
	
}
