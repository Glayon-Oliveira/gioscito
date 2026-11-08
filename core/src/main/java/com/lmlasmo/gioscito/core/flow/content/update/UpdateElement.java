package com.lmlasmo.gioscito.core.flow.content.update;

public interface UpdateElement<P extends UpdateElement<?>> {
	
	public P getParent();
	
	
	static <T extends UpdateElement<?>> void removeParent(T value) {
		if(value instanceof SetterElement setter) {
			SetterElement.removeParentOf(setter);
		}else if(value instanceof UnsetterElement unsetter) {
			UnsetterElement.removeParentOf(unsetter);
		}
	}

	static <T extends UpdateElement<?>> void setParent(T value, T parent) {
		if(parent instanceof SetterElement setter) {
			SetterElement.setParent((SetterElement) value, setter);
		}else if(parent instanceof UnsetterElement unsetter) {
			UnsetterElement.setParent((UnsetterElement) value, unsetter);
		}
	}
	
}
