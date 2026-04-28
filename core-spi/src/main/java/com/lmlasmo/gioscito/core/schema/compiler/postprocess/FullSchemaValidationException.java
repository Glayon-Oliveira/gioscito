package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.Collection;
import java.util.Set;

import lombok.Getter;
import lombok.NonNull;

@Getter
public class FullSchemaValidationException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	private Set<ComponentValidationError> errors;
	
	public FullSchemaValidationException(@NonNull Collection<ComponentValidationError> errors) {
		super(buildMessage(errors));
		this.errors = Set.copyOf(errors);
	}
	
	private static String buildMessage(Collection<ComponentValidationError> errors) {
        StringBuilder strBuilder = new StringBuilder("FullSchema validation has errors:\n");
        
        errors.forEach(er -> {
        	boolean isNextLayer = false;
        	
            for (ComponentValidationError e = er; e != null; e = e.getError()) {
            	String tabPrefix = isNextLayer ? "\t\t" : "\t";
            	
                strBuilder.append("%sType error: %s\n".formatted(tabPrefix, e.getName()));
                strBuilder.append("%stMessage: %s\n".formatted(tabPrefix, e.getMessage()));
            }
        	
        	strBuilder.append("\tName: %s\n".formatted(er.getName()));
        	strBuilder.append("\tMessage: %s\n".formatted(er.getMessage()));
        });

        return strBuilder.toString();
    }

}
