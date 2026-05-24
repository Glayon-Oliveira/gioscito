package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public final class FieldParserRegistry extends CloseableRegistry {
	
	public Set<FieldTypeParser> getTypes() {
		return super.get(FieldTypeParser.class);
	}
	
	public Set<FieldPropertyParser> getProperties() {
		return super.get(FieldPropertyParser.class);
	}
	
	public Set<FieldConstraintParser> getConstraints() {
		return super.get(FieldConstraintParser.class);
	}
	
	public FieldParserRegistry withDefault() {
		ServiceLoader.load(FieldParserRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public FieldParserRegistry addType(FieldTypeParser parser) {
		super.add(parser, FieldTypeParser.class);
		return this;
	}
	
	public FieldParserRegistry addProperty(FieldPropertyParser parser) {
		super.add(parser, FieldPropertyParser.class);
		return this;
	}
	
	public FieldParserRegistry addConstraint(FieldConstraintParser parser) {
		super.add(parser, FieldConstraintParser.class);
		return this;
	}
	
	public FieldParserRegistry removeType(Class<FieldTypeParser> clazz) {
		super.remove(clazz, FieldTypeParser.class);
		return this;
	}
	
	public FieldParserRegistry removeProperty(Class<FieldPropertyParser> clazz) {
		super.remove(clazz, FieldPropertyParser.class);
		return this;
	}
	
	public FieldParserRegistry removeConstraint(Class<FieldConstraintParser> clazz) {
		super.remove(clazz, FieldConstraintParser.class);
		return this;
	}

}
