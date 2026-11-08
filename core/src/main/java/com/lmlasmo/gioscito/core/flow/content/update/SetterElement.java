package com.lmlasmo.gioscito.core.flow.content.update;

public interface SetterElement extends UpdateElement<SetterElement> {
	
	static void setParent(SetterElement target, SetterElement parent) {
		if(target instanceof ValueSetterElement valueSetter) {
			valueSetter.setParent(parent);
		}else if(target instanceof MapSetterElement mapSetter) {
			mapSetter.setParent(parent);
		}else if(target instanceof AppendSetterElement appendSetter) {
			appendSetter.setParent(parent);
		}else if(target instanceof IndexSetterElement indexSetter) {
			indexSetter.setParent(parent);
		}
	}
	
	static void removeParentOf(SetterElement element) {
		setParent(element, null);
	}
	
}
