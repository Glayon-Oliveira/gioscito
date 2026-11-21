package com.lmlasmo.gioscito.core.schema;

import com.lmlasmo.gioscito.core.schema.PipeInput.BodyType;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
public class PipeStepOutput {
	
	private OutputType type = OutputType.UNI;
	private OutputBody outputBody;
	private boolean sameBody = false;
	
	public PipeStepOutput(@NonNull OutputBody outputBody) {
		this.outputBody = outputBody;
	}
	
	public PipeStepOutput(@NonNull OutputType type, @NonNull OutputBody outputBody) {
		this.type = type;
		this.outputBody = outputBody;
	}
	
	public PipeStepOutput(boolean sameBody) {
		this.type = OutputType.SAME;
		this.sameBody = sameBody;
	}
	
	public boolean hasBodyDefined() {
		return sameBody || outputBody != null;
	}
	
	public static enum OutputType {
		SAME,
		UNI,
		STREAM
	}
	
	@Getter
	@ToString
	@EqualsAndHashCode
	@RequiredArgsConstructor
	public static class OutputBody {
		
		@NonNull private String dataReference;
		@NonNull private DataType dataType;
		@NonNull private BodyType bodyType;
		
	}
	
}
