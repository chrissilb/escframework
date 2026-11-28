package de.gwasch.code.escframework.node;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.jdom2.JDOMException;

import de.gwasch.code.escframework.node.model.Component;
import de.gwasch.code.escframework.node.model.Node;
import de.gwasch.code.escframework.node.model.Registry;
import de.gwasch.code.escframework.node.parsers.NodeParser;
import de.gwasch.code.escframework.node.registries.GlobalRegistry;
import de.gwasch.code.escframework.node.registries.LocalRegistry;
import de.gwasch.code.escframework.node.registries.RemoteRegistry;

public class NodeManager {
	
	private Node node;
	private List<ComponentManager> componentManagers;
	
	private static NodeManager theInstance = null;
	
	public static NodeManager getInstance() {
		if (theInstance == null) {
			theInstance = new NodeManager();
		}
		
		return theInstance;
	}
	
	private NodeManager() {
		this.node = null;
		componentManagers = new ArrayList<>();
	}
	
	public void loadConfig() throws JDOMException, IOException {
		
	   	Node node = NodeParser.parse();
	   	
	   	this.node = node;
	   	
	   	for (Registry r : node.getRegistries()) {
	   		RemoteRegistry rr = new RemoteRegistry(r.getHost(), r.getPort());
	   		GlobalRegistry.getInstance().addRemoteRegistry(r.getName(), rr);
	   	}
	   	
    	for (Component c : node.getComponents()) {
    		add(c);
    	}
	}
	
	public void add(Component component) {
		ComponentManager cm = new ComponentManager(component);
		componentManagers.add(cm);
		LocalRegistry.getInstance().register(component.getQualifiedName(), cm);
	}
	
	public void resolveDependencies() {
		
		for (ComponentManager cm : componentManagers) {
			cm.resolveDependencies();
		}
	}
		
	public void doAutostart() {
		
		for (ComponentManager cm : componentManagers) {
			if (cm.getModel().isAutostart()) {
				cm.start();
			}
		}
	}
	
	public Node getNode() {
		return node;
	}
	
	public List<ComponentManager> getComponentManagers() {
		return componentManagers;
	}
}
