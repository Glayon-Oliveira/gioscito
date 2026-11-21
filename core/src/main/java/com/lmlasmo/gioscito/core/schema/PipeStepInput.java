package com.lmlasmo.gioscito.core.schema;

import java.util.Map;

import com.lmlasmo.gioscito.core.schema.PipeInput.BodyType;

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
@RequiredArgsConstructor
@AllArgsConstructor
public class PipeStepInput {

	@NonNull private InputType type = InputType.UNI;
	@NonNull private String dataReference;
	@NonNull private DataType dataType;
	private final BodyType bodyType;
	private Map<String, String> binding = Map.of();
	
	public PipeStepInput(@NonNull InputType type) {
		this.type = type;
		bodyType = null;
	}
	
	public boolean dataReferenceIsDefined() {
		return dataType != null && dataReference != null;
	}
	
	public static enum InputType {
		UNI,
		STREAM,
		EITHER
	}
	
}
