package com.lmlasmo.gioscito.core.schema;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NonNull;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode
@AllArgsConstructor
public class PipeSchema {

	@NonNull private String name;
	@NonNull private List<String> command;
	@NonNull private String method;
	@NonNull private PipeInput input;
	@NonNull private PipeOutput output;
	@NonNull private List<PipeStep> steps;
	
}
