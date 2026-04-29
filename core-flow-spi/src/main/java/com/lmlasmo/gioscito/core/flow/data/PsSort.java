package com.lmlasmo.gioscito.core.flow.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PsSort {
	
	@Getter private Direction direction = Direction.ASC;

	@NonNull private List<String> properties;
	
	public PsSort(Direction direction, List<String> properties) {
		this(properties);
		this.direction = direction;
	}
	
	public List<String> getProperties() {
		return Collections.unmodifiableList(properties);
	}
	
	public PsSort asc() {
		this.direction = Direction.ASC;
		return this;
	}

	public PsSort desc() {
		this.direction = Direction.DESC;
		return this;
	}
	
	public boolean isAsc() {
		return this.direction == Direction.ASC;
	}

	public static PsSort by(String... props) {
		return new PsSort(Arrays.asList(props));
	}
	
	public static enum Direction {
		ASC,
		DESC
	}
}
