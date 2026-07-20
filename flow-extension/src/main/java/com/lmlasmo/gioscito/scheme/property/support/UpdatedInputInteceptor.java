package com.lmlasmo.gioscito.scheme.property.support;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdatedInputInteceptor implements InputInteceptor {

	@NonNull private Set<String> restrictedFields;
	
	@SuppressWarnings("unchecked")
	@Override
	public <U extends ReactiveSingler<R>, R> U intecept(U singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return (U) singler.flatMap(c -> {
			if(c instanceof UpdateContent update) {
				return (U) processUpdate(update, restrictedFields, builder);
			}
			
			return builder.build(c);
		});
	}
	
	private ReactiveSingler<UpdateContent> processUpdate(UpdateContent update, Set<String> restrictedFields, SinglerContextBuilder builder) {
		if(update.getSetter().isEmpty() && update.getUnsetter().isEmpty()) {
			return builder.build(update);
		}
		
		Set<String> lockedFields = new LinkedHashSet<>();
		Set<String> paths = update.extractPaths(true);
		
		restrictedFields.forEach(f -> {
			String protectedPath = normalize(f);
			
			for(String path: paths) {
				String affectedPath = path.contains("[+]")
						? normalize(path.substring(0, path.indexOf("[+]") + 3))
						: normalize(path);
				
				if(affectedPath.equals(protectedPath) || affectedPath.startsWith(protectedPath)) {
					lockedFields.add(affectedPath);
					continue;
				}
				
				if(!protectedPath.startsWith(affectedPath)) {
					continue;
				}
				
				if(f.contains("[]") && !f.endsWith("[]")) {
					String subPath = normalize(f.substring(0, f.indexOf("[]", affectedPath.length())+2));
					
					if(subPath.equals(affectedPath)) {
						continue;
					}
				}
				
				lockedFields.add(affectedPath);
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