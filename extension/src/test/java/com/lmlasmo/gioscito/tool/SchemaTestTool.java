package com.lmlasmo.gioscito.tool;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashSet;
import java.util.Random;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.SchemaGenerator;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaGeneratorBuilder;
import com.lmlasmo.gioscito.core.schema.compiler.SchemaLoader;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentTransformerRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ResourceComponentParserRegistration;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.core.util.Registration;
import com.lmlasmo.gioscito.schema.compiler.YAMLSchemaLoader;

import lombok.Getter;

@Getter
public final class SchemaTestTool {
	
	private FieldParserRegistry fieldParserRegistry = FieldParserRegistry.open();
	private ResourceComponentParserRegistry resourceParserRegistry = ResourceComponentParserRegistry.open();
	private ComponentValidatorRegistry validatorRegistry = ComponentValidatorRegistry.open();
	private ComponentTransformerRegistry transformerRegistry = ComponentTransformerRegistry.open();

	public static Set<FieldParserRegistration> register(FieldParserRegistry registry) {
		ServiceLoader<FieldParserRegistration> loader = ServiceLoader.load(FieldParserRegistration.class);
		
		Set<FieldParserRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && !re.getDenyNull().isEmpty()) {
				return;
			}
		
			r.add(registry);
		});
		
		return registrations;
	}
	
	public static Set<ResourceComponentParserRegistration> register(ResourceComponentParserRegistry registry) {
		ServiceLoader<ResourceComponentParserRegistration> loader = ServiceLoader.load(ResourceComponentParserRegistration.class);
		
		Set<ResourceComponentParserRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && !re.getDenyNull().isEmpty()) {
				return;
			}
		
			r.add(registry);
		});
		
		return registrations;
	}
	
	public static Set<ComponentValidatorRegistration> register(ComponentValidatorRegistry registry) {
		ServiceLoader<ComponentValidatorRegistration> loader = ServiceLoader.load(ComponentValidatorRegistration.class);
		
		Set<ComponentValidatorRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && !re.getDenyNull().isEmpty()) {
				return;
			}
		
			r.add(registry);
		});
		
		return registrations;
	}
	
	public static Set<ComponentTransformerRegistration> register(ComponentTransformerRegistry registry) {
		ServiceLoader<ComponentTransformerRegistration> loader = ServiceLoader.load(ComponentTransformerRegistration.class);
		
		Set<ComponentTransformerRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && !re.getDenyNull().isEmpty()) {
				return;
			}
		
			r.add(registry);
		});
		
		return registrations;
	}
	
	public void register() {
		register(fieldParserRegistry).forEach(Registration::register);
		register(resourceParserRegistry).forEach(Registration::register);
		register(validatorRegistry).forEach(Registration::register);
		register(transformerRegistry).forEach(Registration::register);
	}
	
	public SchemaGenerator generator(SchemaLoader loader) {
		register();
		
		return SchemaGeneratorBuilder.newInstance(loader)
					.withRegistry(fieldParserRegistry)
					.withRegistry(resourceParserRegistry)
					.withRegistry(validatorRegistry)
					.withRegistry(transformerRegistry)
					.build();
	}
	
	public SchemaLoader yaml() {
		return new YAMLSchemaLoader();
	}
	
	public FullSchema loadSchema(String resource) throws IOException {
		InputStream input = SchemaTestTool.class.getResourceAsStream(resource);

		return generator(yaml()).generate(input);
	}
	
	public FullSchema loadSchemaFromFile(String resource) throws IOException {
		InputStream input = SchemaTestTool.class.getResourceAsStream(resource);
		
		File file = File.createTempFile("target/test/schema", new Random().nextInt()+".yaml");
		file.deleteOnExit();

		try (FileOutputStream output = new FileOutputStream(file)) {
			input.transferTo(output);
		}

		return generator(yaml()).generate(file);
	}
}
