package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.SnapshotProperty;
import com.lmlasmo.gioscito.scheme.property.SnapshotProperty.AliasPair;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

public class SnapshotPropertyParser implements FieldPropertyParser {

	public static final Set<String> EXPECTED_OPTIONS = Set.of("path", "alias");
	public static final String PATH_REGEX = "^(?=.*[A-Za-z])[A-Za-z0-9_-]+$";
	
	@Override
	public boolean matcher(String key) {
		return key.equals("snapshot");
	}

	@SuppressWarnings("unchecked")
	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		if(value instanceof Collection<?> paths) {
			Set<AliasPair> aliasPairs = new LinkedHashSet<>();
			
			for(Object item: paths) {
				if(item == null) {
					return ResultErrorHelper.mountPropertyError("Snapshot", "The values of list cannot be null");
				}

				Object pathResult = null;
				Object aliasResult = null;
				
				if(item instanceof Map<?,?> map) {
					if(!EXPECTED_OPTIONS.containsAll(map.keySet())) {
						return ResultErrorHelper.mountPropertyError(
								"Snapshot",
								"The available options: " + String.join(", ", EXPECTED_OPTIONS)
								);
					}
					
					pathResult = resolvePath(map);
					aliasResult = resolveAlias(map);
				}else {
					pathResult = resolvePath(item.toString());
				}
				
				if(pathResult instanceof FieldPropertyParserResult result) {
					return result;
				}

				if(aliasResult instanceof FieldPropertyParserResult result) {
					return result;
				}
				
				String path = pathResult.toString();
				String alias = aliasResult == null ? path : aliasResult.toString();
				
				aliasPairs.add(new AliasPair(path, alias));
			}
			
			ComponentParserError error = validateAliases(aliasPairs);
			
			if(error != null) {
				return new FieldPropertyParserResult<>(error);
			}
			
			return new FieldPropertyParserResult<>(new SnapshotProperty(aliasPairs));
		}else {
			return ResultErrorHelper.mountPropertyError("Snapshot", "Expected a path list");
		}
	}
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of(CollectionReferenceType.class);
	}
	
	private Object resolvePath(Map<?,?> map) {
		if(!map.containsKey("path")) {
			return ResultErrorHelper.mountPropertyError("Snapshot", "Must has 'path'");
		}else if(map.get("path") == null) {
			return ResultErrorHelper.mountPropertyError("Snapshot", "The path value cannot be null");
		}
		
		String path = map.get("path").toString();
		
		return resolvePath(path);
	}
	
	private Object resolvePath(String path) {
		if(path.isBlank()) {
			return ResultErrorHelper.mountPropertyError("Snapshot", "The path value cannot be blank");
		}
		
		for(String part: path.split("\\.")) {
			if(!part.matches(PATH_REGEX)) {
				return ResultErrorHelper.mountPropertyError(
						"Snapshot",
						"The parts of path must include at least one letter and only use letters, numbers, '-', or '_'"
						);
			}
		}
		
		return path;
	}
	
	private Object resolveAlias(Map<?,?> map) {
		if(!map.containsKey("alias")) {
			return null;
		}
		
		Object aliasValue = map.get("alias");
		
		if(aliasValue == null) {
			return ResultErrorHelper.mountPropertyError("Snapshot", "Alias cannot be null");
		}
		
		String alias = aliasValue.toString();
		
		return resolveAlias(alias);
	}
	
	private Object resolveAlias(String alias) {
		if(alias.isBlank()) {
			return ResultErrorHelper.mountPropertyError("Snapshot", "Alias cannot be blank");
		}
		
		for(String part: alias.split("\\.")) {
			if(!part.matches(PATH_REGEX)) {
				return ResultErrorHelper.mountPropertyError(
						"Snapshot",
						"The parts of alias must include at least one letter and only use letters, numbers, '-', or '_'"
						);
			}
		}
		
		return alias;
	}
	
	private ComponentParserError validateAliases(Set<AliasPair> aliases) {
	    for(AliasPair pair: aliases) {
	    	String alias = pair.getAlias();
	    	
	    	AtomicInteger errorType = new AtomicInteger(-1);
			
	    	AliasPair conflited = aliases.stream()
					.filter(cp -> !pair.equals(cp))
					.filter(cp -> {
						String otherAlias = cp.getAlias();
						
						if(errorType.get() != -1) {
							return false;
						}
						
						if(otherAlias.startsWith(alias) && otherAlias.equals(alias)) {
							errorType.set(1);
							return true;
						}else if(otherAlias.equals(alias)) {
							errorType.set(2);
							return true;
						}
						
						return false;
					})
					.findFirst()
					.orElse(null);
	    	
			if(conflited != null) {
				String message = errorType.get() == 1
						? "Alias '" + alias + "' conflits with descendent alias '"+conflited.getAlias()+"'"
						: "Alias '" + alias + "' defines a equal alias that '"+conflited.getAlias()+"'";
				
				return new ComponentParserError(alias, message);
			}
	    }
	    
	    return null;
	}
	
}