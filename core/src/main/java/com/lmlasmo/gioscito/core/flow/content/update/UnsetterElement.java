package com.lmlasmo.gioscito.core.flow.content.update;

public interface UnsetterElement extends UpdateElement<UnsetterElement> {
	
	static void setParent(UnsetterElement target, UnsetterElement parent) {
		if(target instanceof ValueUnsetterElement valueUnsetter) {
			valueUnsetter.setParent(parent);
		}else if(target instanceof MapUnsetterElement mapUnsetter) {
			mapUnsetter.setParent(parent);
		}else if(target instanceof IndexUnsetterElement indexUnsetter) {
			indexUnsetter.setParent(parent);
		}
	}
	
	static void removeParentOf(UnsetterElement element) {
		setParent(element, null);
	}
	
}
