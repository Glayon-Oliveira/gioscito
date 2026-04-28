package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.ServiceLoader;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public final class FieldParserRegistry extends CloseableRegistry {
	
	private LinkedHashSet<FieldTypeParser> originalTypes = new LinkedHashSet<>();
	private LinkedHashSet<FieldPropertyParser> originalProperties = new LinkedHashSet<>();
	private LinkedHashSet<FieldConstraintParser> originalConstraints = new LinkedHashSet<>();
	
	@Getter
	private Set<FieldTypeParser> types = Collections.unmodifiableSet(originalTypes);
	
	@Getter
	private Set<FieldPropertyParser> properties = Collections.unmodifiableSet(originalProperties);
	
	@Getter
	private Set<FieldConstraintParser> constraints = Collections.unmodifiableSet(originalConstraints);
	
	public FieldParserRegistry withDefault() {
		ServiceLoader.load(FieldParserRegistration.class)
		.forEach(r -> r.register(this));
		
		return this;
	}
	
	public FieldParserRegistry addType(FieldTypeParser parser) {
		super.add(parser, this.originalTypes);
		return this;
	}
	
	public FieldParserRegistry addProperty(FieldPropertyParser parser) {
		super.add(parser, this.originalProperties);
		return this;
	}
	
	public FieldParserRegistry addConstraint(FieldConstraintParser parser) {
		super.add(parser, this.originalConstraints);
		return this;
	}
	
	public FieldParserRegistry removeType(Class<FieldTypeParser> clazz) {
		super.remove(clazz, originalTypes);
		return this;
	}
	
	public FieldParserRegistry removeProperty(Class<FieldPropertyParser> clazz) {
		super.remove(clazz, originalProperties);
		return this;
	}
	
	public FieldParserRegistry removeConstraint(Class<FieldConstraintParser> clazz) {
		super.remove(clazz, originalConstraints);
		return this;
	}

}
