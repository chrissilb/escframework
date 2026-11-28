package de.gwasch.code.escframework.node.model;

import de.gwasch.code.escframework.node.NodeManager;
import de.gwasch.code.escframework.states.states.DependencyType;

public class Dependency {

	private String ref;
	private DependencyType startType;
	private DependencyType stopType;
	
	public Dependency() {
		ref = null;
		startType = DependencyType.Passive;
		stopType = DependencyType.Active;
	}
	
	public String getQualifiedRef() {
		String ref = getRef();
		
		if (ref.contains(".")) {
			return ref;
		}		
		
		if (ref.length() == 0) {
			return ref;
		}
		
		Node node = NodeManager.getInstance().getNode();
		String nodeName = node.getName();
				
		return nodeName + "." + ref;
	}
	
	public String getRef() {
		return ref;
	}
	
	public void setRef(String ref) {
		this.ref = ref;
	}
	
	public DependencyType getStartType() {
		return startType;
	}
	
	public void setStartType(DependencyType startType) {
		this.startType = startType;
	}
	
	public DependencyType getStopType() {
		return stopType;
	}
	
	public void setStopType(DependencyType stopType) {
		this.stopType = stopType;
	}
}
