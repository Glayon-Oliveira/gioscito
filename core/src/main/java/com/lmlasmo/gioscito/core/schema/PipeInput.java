package com.lmlasmo.gioscito.core.schema;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor(force = true)
@AllArgsConstructor
public class PipeInput {

	@NonNull private String dataReference;
	@NonNull private DataType type;
	
	private final Query query;
	private final Body body;
	
	@NonNull private Set<Param> params = Set.of();
	@NonNull private Set<String> headers = Set.of();
	
	public boolean isDefined() {
		return type != null && dataReference != null;
	}

	
	
	public static enum BodyType {
		NORMAL,
		UPDATE
	}
	
	@Getter
	@ToString	
	@RequiredArgsConstructor
	@AllArgsConstructor
	public static class Body {
		
		@NonNull private BodyType type;
		@NonNull private Set<String> ignoredFields = Set.of();
		
	}
	
	@Getter
	@ToString
	public static class Query {
		
		private Set<String> allowedFields;
		private Set<String> ignoredFields;
		
		public Query(@NonNull Set<String> fields, boolean allow) {
			if(allow) {
				this.allowedFields = fields;
			}else {
				this.ignoredFields = fields;
			}
		}
		
		public boolean isAllowList() {
			return allowedFields != null;
		}
		
	}
	
	@Getter
	@ToString
	@EqualsAndHashCode
	@AllArgsConstructor
	public static class Param {
		
		@NonNull private String name;
		@NonNull private String field;
		private boolean required;
		
	}
	
}
