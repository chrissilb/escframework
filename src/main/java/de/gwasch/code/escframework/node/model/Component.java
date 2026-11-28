package de.gwasch.code.escframework.node.model;

import java.util.ArrayList;
import java.util.List;

import de.gwasch.code.escframework.node.NodeManager;

/**
 * Configuration model of a component within a {@link Node}, including its name,
 * implementation class source, autostart flag, parameters, and dependencies.
 */
public class Component {

	private String name;
	private String source;
	private boolean autostart;
	
	private List<Param> params;
	private List<Dependency> dependencies;
	
	/**
	 * Constructs an empty {@code Component} model with default settings.
	 */
	public Component() {
		name = "";
		source ="";
		autostart = false;
		
		params = new ArrayList<>();
		dependencies = new ArrayList<>();
	}
	
	/**
	 * Returns the node-qualified component name ({@code <nodeName>.<componentName>}).
	 *
	 * @return the qualified component name
	 */
	public String getQualifiedName() {
		Node node = NodeManager.getInstance().getNode();
		String nodeName = node.getName();
		
		return nodeName + "." + name;
	}
	
	/**
	 * Returns the local component name.
	 *
	 * @return the component name
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * Sets the local component name.
	 *
	 * @param name the component name
	 */
	public void setName(String name) {
		this.name = name;
	}
	
	/**
	 * Resolves and returns the fully qualified implementation class name, falling
	 * back to the component name and node base path when unqualified.
	 *
	 * @return the fully qualified implementation class name
	 */
	public String getQualifiedSource() {
		
		String source = getSource();
		
		if (source.contains(".")) {
			return source;
		}		
		
		if (source.length() == 0) {
			source = name;
		}
		
		Node node = NodeManager.getInstance().getNode();
		String path = node.getPath();
		
		if (path.length() == 0) {
			return source;
		}
		
		return path + "." + source;
	}
	
	/**
	 * Returns the configured implementation class source string.
	 *
	 * @return the source string
	 */
	public String getSource() {
		return source;
	}
	
	/**
	 * Sets the implementation class source string.
	 *
	 * @param source the source string
	 */
	public void setSource(String source) {
		this.source = source;
	}
	
	/**
	 * Returns whether this component should be started automatically after loading.
	 *
	 * @return {@code true} if autostart is enabled
	 */
	public boolean isAutostart() {
		return autostart;
	}
	
	/**
	 * Sets whether this component should be started automatically after loading.
	 *
	 * @param autostart {@code true} to enable autostart
	 */
	public void setAutostart(boolean autostart) {
		this.autostart = autostart;
	}
	
	/**
	 * Adds a configuration parameter to this component.
	 *
	 * @param param the parameter to add
	 */
	public void addParam(Param param) {
		params.add(param);
	}
	
	/**
	 * Returns the list of configuration parameters for this component.
	 *
	 * @return the list of parameters
	 */
	public List<Param> getParams() {
		return params;
	}
	
	/**
	 * Adds a dependency definition to this component.
	 *
	 * @param dependency the dependency to add
	 */
	public void addDependency(Dependency dependency) {
		dependencies.add(dependency);
	}
	
	/**
	 * Returns the list of dependencies declared for this component.
	 *
	 * @return the list of dependencies
	 */
	public List<Dependency> getDependencies() {
		return dependencies;
	}
}
