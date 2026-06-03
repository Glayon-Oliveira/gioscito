package com.lmlasmo.gioscito.scheme.compiler;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Map;

import org.yaml.snakeyaml.Yaml;

import com.lmlasmo.gioscito.core.scheme.compiler.SchemeLoader;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class YAMLSchemeLoader implements SchemeLoader {
	
	@NonNull private Yaml yaml;
	
	public YAMLSchemeLoader() {
		this.yaml = new Yaml();
	}

	@SuppressWarnings("unchecked")
	@Override
	public Map<String, Object> load(File file) {
		try {
			FileInputStream input = new FileInputStream(file);
			
			return (Map<String, Object>) yaml.loadAs(input, Map.class);
		} catch (FileNotFoundException e) {
			throw new RuntimeException(e);
		}
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Map<String, Object> load(InputStream stream) {
		return (Map<String, Object>) yaml.loadAs(stream, Map.class);
	}

	
}
