package com.lmlasmo.gioscito.core.schema.compiler;

import java.io.File;
import java.io.InputStream;
import java.util.Map;

public interface SchemaLoader {
	
	public Map<String, Object> load(File file);
	
	public Map<String, Object> load(InputStream stream);
	
}
