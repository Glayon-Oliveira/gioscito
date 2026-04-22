package com.lmlasmo.gioscito.core.flow.security;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class SecurityFilterFactoryRegistry extends CloseableRegistry {

	private LinkedHashSet<SecurityFilterFactory> originalFactories = new LinkedHashSet<>();
	
	@Getter
	private Set<SecurityFilterFactory> factories = Collections.unmodifiableSet(originalFactories);
	
	public SecurityFilterFactoryRegistry add(SecurityFilterFactory factory) {
		super.add(factory, originalFactories);
		return this;
	}
	
}
