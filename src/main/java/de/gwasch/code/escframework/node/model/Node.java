package de.gwasch.code.escframework.node.model;

import java.util.ArrayList;
import java.util.List;

import de.gwasch.code.escframework.node.Server;

public class Node {

	private String name;
	private int port;
	private String path;
	private List<Registry> registries;
	private List<Component> components;
	
	public Node() {
		name = "";
		port = Server.PORT;
		path = "";
		registries = new ArrayList<>();
		components = new ArrayList<>();		
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public int getPort() {
		return port;
	}
	
	public void setPort(int port) {
		this.port = port;
	}
	
	public String getPath() {
		return path;
	}
	
	public void setPath(String path) {
		this.path = path;
	}
	
	public void addRegistry(Registry registry) {
		registries.add(registry);
	}
	
	public List<Registry> getRegistries() {
		return registries;
	}
	
	public void addComponent(Component component) {
		components.add(component);
	}
	
	public List<Component> getComponents() {
		return components;
	}
}
