package com.lmlasmo.gioscito.core.flow.content;

import java.util.Map;

import com.lmlasmo.gioscito.core.util.RegistryMap;

import lombok.NonNull;

public class FieldContentParserMap extends RegistryMap<String, FieldContentParser> {

	public FieldContentParserMap(@NonNull Map<String, FieldContentParser> map) {
		super(map);
	}

}
