package com.lmlasmo.gioscito.schema.property.defaultproperty;

import java.util.Set;

import com.lmlasmo.gioscito.core.util.CloseableRegistry;

import lombok.NoArgsConstructor;

@NoArgsConstructor(staticName = "open")
public class DefaultPropertyOptionParserRegistry extends CloseableRegistry {
	
	public Set<DefaultPropertyOptionParser> getOptions() {
		return super.get(DefaultPropertyOptionParser.class);
	}
	
	public DefaultPropertyOptionParserRegistry add(DefaultPropertyOptionParser parser) {
		super.add(parser, DefaultPropertyOptionParser.class);
		return this;
	}
	
}
