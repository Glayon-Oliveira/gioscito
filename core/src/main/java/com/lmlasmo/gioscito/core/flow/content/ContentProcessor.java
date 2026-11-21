package com.lmlasmo.gioscito.core.flow.content;

import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class ContentProcessor {

	@Getter @NonNull private String name;
	@NonNull private ContentParser parser;
	@NonNull private ContentValidator validator;
	@NonNull private ContentTransformer transformer;
	@Getter boolean collection = false;
	
	public Content process(Content content) {
		Content result = parser.parse(content);
		
		result = transformer.transformByFields(content, true);
		validator.validateByFields(result);
		result = transformer.transformByFields(result, false);
		
		result = transformer.transformerByAttributes(result, true);
		validator.validateByAttributes(content);
		result = transformer.transformerByAttributes(result, false);
		
		return result;
	}
	
	public UpdateContent process(UpdateContent content) {
		UpdateContent result = parser.parse(content);
		
		result = transformer.transformByFields(content, true);
		validator.validateByFields(result);
		result = transformer.transformByFields(result, false);
		
		result = transformer.transformerByAttributes(result, true);
		validator.validateByAttributes(content);
		result = transformer.transformerByAttributes(result, false);
		
		return result;
	}
	
	public Content parse(Content content) {
		return parser.parse(content);
	}
	
	public UpdateContent parse(UpdateContent update) {
		return parser.parse(update);
	}
	
}
