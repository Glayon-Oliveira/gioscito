package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.DecimalContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.DecimalTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DecimalTypeSupport {

	public static DecimalTypeParser typeParser() {
		return new DecimalTypeParser();
	}
	
	public static DecimalContentParserFactory contentParserFactory() {
		return new DecimalContentParserFactory();
	}
	
}
