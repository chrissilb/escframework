package de.gwasch.code.escframework.node.model;

import de.gwasch.code.escframework.node.NodeManager;
import de.gwasch.code.escframework.states.states.DependencyType;

/**
 * Configuration model describing a component's dependency on another component
 * together with its start and stop {@link DependencyType}.
 */
public class Dependency {

	private String ref;
	private DependencyType startType;
	private DependencyType stopType;
	
	/**
	 * Constructs a {@code Dependency} with default passive start and active stop types.
	 */
	public Dependency() {
		ref = null;
		startType = DependencyType.Passive;
		stopType = DependencyType.Active;
	}
	
	/**
	 * Returns the node-qualified reference name, prepending the current node name
	 * if {@link #getRef()} is unqualified.
	 *
	 * @return the qualified dependency reference
	 */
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
	
	/**
	 * Returns the configured dependency reference name.
	 *
	 * @return the reference name
	 */
	public String getRef() {
		return ref;
	}
	
	/**
	 * Sets the dependency reference name.
	 *
	 * @param ref the reference name
	 */
	public void setRef(String ref) {
		this.ref = ref;
	}
	
	/**
	 * Returns the dependency type applied during component startup.
	 *
	 * @return the start dependency type
	 */
	public DependencyType getStartType() {
		return startType;
	}
	
	/**
	 * Sets the dependency type applied during component startup.
	 *
	 * @param startType the start dependency type
	 */
	public void setStartType(DependencyType startType) {
		this.startType = startType;
	}
	
	/**
	 * Returns the dependency type applied during component shutdown.
	 *
	 * @return the stop dependency type
	 */
	public DependencyType getStopType() {
		return stopType;
	}
	
	/**
	 * Sets the dependency type applied during component shutdown.
	 *
	 * @param stopType the stop dependency type
	 */
	public void setStopType(DependencyType stopType) {
		this.stopType = stopType;
	}
}
