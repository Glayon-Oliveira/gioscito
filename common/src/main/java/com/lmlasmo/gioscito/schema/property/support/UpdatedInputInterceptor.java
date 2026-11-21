package com.lmlasmo.gioscito.schema.property.support;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent.KeyOptions;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdatedInputInterceptor implements InputInterceptor {

	@NonNull private Set<String> restrictedFields;
	
	@SuppressWarnings("unchecked")
	@Override
	public <T extends ContentDefinition> ReactiveSingler<T> intecept(ReactiveSingler<T> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.flatMap(c -> {
			if(c instanceof UpdateContent update) {
				return (ReactiveSingler<T>) processUpdate(update, restrictedFields, builder);
			}
			
			return builder.build(c);
		});
	}
	
	private ReactiveSingler<UpdateContent> processUpdate(UpdateContent update, Set<String> restrictedFields, SinglerContextBuilder builder) {
		if(update.getSetter().isEmpty() && update.getUnsetter().isEmpty()) {
			return builder.build(update);
		}
		
		KeyOptions options = KeyOptions.options().usePathMode();
		
		Set<String> lockedFields = new LinkedHashSet<>();
		Set<String> paths = update.pathSet(options);
		
		restrictedFields.forEach(f -> {
			String protectedPath = normalize(f);
			
			for(String path: paths) {
				String affectedPath = normalize(path);
				
				if(affectedPath.equals(protectedPath) || affectedPath.startsWith(protectedPath)) {
					lockedFields.add(affectedPath);
					continue;
				}
				
				if(!protectedPath.startsWith(affectedPath)) {
					continue;
				}
				
				lockedFields.add(protectedPath);
			}
		});
		
		if(!lockedFields.isEmpty()) {
			return builder.error(() -> new UpdateNotAllowedException(lockedFields));
		}
		
		return builder.build(update);
	}
	
	private String normalize(String field) {
		return field.replaceAll("\\[.*?\\]", "");
	}
	
}