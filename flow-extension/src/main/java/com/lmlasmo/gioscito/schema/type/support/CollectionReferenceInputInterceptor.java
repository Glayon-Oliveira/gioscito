package com.lmlasmo.gioscito.schema.type.support;

import java.util.Map;
import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionReferenceInputInterceptor implements InputInterceptor {
	
	@NonNull private CRUDRepository repository;
	@NonNull Map<String, String> references;
	
	@SuppressWarnings("unchecked")
	@Override
	public <U extends ReactiveSingler<R>, R> U intecept(U singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return (U) singler.flatMap(obj -> {
			return builder.context(ctx -> {
				Object id = ctx.get("id");
				
				if(obj instanceof Content content) {
					for(Entry<String, Object> ey: content) {
						if(ey.getValue() == null) continue;
						
						if(references.containsKey(ey.getKey()) && id.equals(ey.getValue().toString())) {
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