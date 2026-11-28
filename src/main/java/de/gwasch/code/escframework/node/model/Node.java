package de.gwasch.code.escframework.node.model;

import java.util.ArrayList;
import java.util.List;

import de.gwasch.code.escframework.node.Server;

/**
 * Configuration model representing a runtime node with its name, port, base
 * package path, remote registries, and deployed components.
 */
public class Node {

	private String name;
	private int port;
	private String path;
	private List<Registry> registries;
	private List<Component> components;
	
	/**
	 * Constructs a {@code Node} model with default settings.
	 */
	public Node() {
		name = "";
		port = Server.PORT;
		path = "";
		registries = new ArrayList<>();
		components = new ArrayList<>();		
	}
	
	/**
	 * Returns the node name.
	 *
	 * @return the node name
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * Sets the node name.
	 *
	 * @param name the node name
	 */
	public void setName(String name) {
		this.name = name;
	}
	
	/**
	 * Returns the TCP port used by this node.
	 *
	 * @return the port number
	 */
	public int getPort() {
		return port;
	}
	
	/**
	 * Sets the TCP port used by this node.
	 *
	 * @param port the port number
	 */
	public void setPort(int port) {
		this.port = port;
	}
	
	/**
	 * Returns the default package path for resolving unqualified component classes.
	 *
	 * @return the base package path
	 */
	public String getPath() {
		return path;
	}
	
	/**
	 * Sets the default package path for resolving unqualified component classes.
	 *
	 * @param path the base package path
	 */
	public void setPath(String path) {
		this.path = path;
	}
	
	/**
	 * Adds a remote {@link Registry} configuration to this node.
	 *
	 * @param registry the registry to add
	 */
	public void addRegistry(Registry registry) {
		registries.add(registry);
	}
	
	/**
	 * Returns all remote {@link Registry} configurations for this node.
	 *
	 * @return the list of registries
	 */
	public List<Registry> getRegistries() {
		return registries;
	}
	
	/**
	 * Adds a {@link Component} configuration to this node.
	 *
	 * @param component the component to add
	 */
	public void addComponent(Component component) {
		components.add(component);
	}
	
	/**
	 * Returns all {@link Component} configurations deployed on this node.
	 *
	 * @return the list of components
	 */
	public List<Component> getComponents() {
		return components;
	}
}
