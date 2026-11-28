package de.gwasch.code.escframework.node.model;

import java.util.ArrayList;
import java.util.List;

import de.gwasch.code.escframework.node.NodeManager;

public class Component {

	private String name;
	private String source;
	private boolean autostart;
	
	private List<Param> params;
	private List<Dependency> dependencies;
	
	public Component() {
		name = "";
		source ="";
		autostart = false;
		
		params = new ArrayList<>();
		dependencies = new ArrayList<>();
	}
	
	public String getQualifiedName() {
		Node node = NodeManager.getInstance().getNode();
		String nodeName = node.getName();
		
		return nodeName + "." + name;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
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
	
	public String getSource() {
		return source;
	}
	
	public void setSource(String source) {
		this.source = source;
	}
	
	public boolean isAutostart() {
		return autostart;
	}
	
	public void setAutostart(boolean autostart) {
		this.autostart = autostart;
	}
	
	public void addParam(Param param) {
		params.add(param);
	}
	
	public List<Param> getParams() {
		return params;
	}
	
	public void addDependency(Dependency dependency) {
		dependencies.add(dependency);
	}
	
	public List<Dependency> getDependencies() {
		return dependencies;
	}
}
