package com.lmlasmo.gioscito.schema.type.support;

import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionReferenceInputInterceptor implements InputInterceptor {
	
	@NonNull private CRUDRepository repository;
	@NonNull Map<String, String> references;
	
	@Override
	public <T extends ContentDefinition> ReactiveSingler<T> intecept(ReactiveSingler<T> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.flatMap(obj -> {
			return builder.context(ctx -> {
				Object id = ctx.get("id");
				
				Content content = null;
				
				if(obj instanceof Content) {
					content = (Content) obj;
				}else if(obj instanceof UpdateContent update) {
					content = update.toContent();
				}
				
				if(content != null) {
					for(Entry<String, Object> ey: content) {
						if(ey.getValue() == null || !references.containsKey(ey.getKey())) continue;
						
						if(id.equals(ey.getValue().toString()) || (ey.getValue() instanceof Collection<?> values && values.contains(id))) {
							return builder.error(() -> {
								return new CollectionReferenceCycleException(
										"The '%s' field cannot reference an entry from its own collection".formatted(ey.getKey())
										);
							});
						}
					}
				}
				
				return builder.build(obj);
			});
		});
	}
	
}