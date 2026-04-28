package com.lmlasmo.gioscito.core.scheme.compiler;

import java.io.File;
import java.util.Map;

public interface SchemeLoader {
	
	public Map<String, Object> load(File file);
	
}
