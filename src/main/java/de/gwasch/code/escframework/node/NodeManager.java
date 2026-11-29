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

/**
 * Singleton manager that loads node configuration, registers local and remote
 * registries, resolves component dependencies, and triggers autostart components.
 */
public class NodeManager {
	
	private Node node;
	private List<ComponentManager> componentManagers;
	
	private static NodeManager theInstance = null;
	
	/**
	 * Returns the singleton {@code NodeManager} instance.
	 *
	 * @return the singleton instance
	 */
	public static synchronized NodeManager getInstance() {
		if (theInstance == null) {
			theInstance = new NodeManager();
		}
		
		return theInstance;
	}
	
	private NodeManager() {
		this.node = null;
		componentManagers = new ArrayList<>();
	}
	
	/**
	 * Loads the default {@code node.xml} configuration via {@link NodeParser#parse()},
	 * registers remote registries, and creates managers for all configured components.
	 *
	 * @throws JDOMException if parsing the node XML configuration fails
	 * @throws IOException   if reading the node configuration file fails
	 */
	public void loadConfig() throws JDOMException, IOException {
		loadConfig("node.xml");
	}

	/**
	 * Loads the specified node configuration file via {@link NodeParser#parse(String)},
	 * registers remote registries, and creates managers for all configured components.
	 *
	 * @param fileName the path to the XML node configuration file
	 * @throws JDOMException if parsing the node XML configuration fails
	 * @throws IOException   if reading the node configuration file fails
	 */
	public void loadConfig(String fileName) throws JDOMException, IOException {
		
	   	Node node = NodeParser.parse(fileName);
	   	
	   	this.node = node;
	   	
	   	for (Registry r : node.getRegistries()) {
	   		RemoteRegistry rr = new RemoteRegistry(r.getHost(), r.getPort());
	   		GlobalRegistry.getInstance().addRemoteRegistry(r.getName(), rr);
	   	}
	   	
    	for (Component c : node.getComponents()) {
    		add(c);
    	}
	}

	/**
	 * Resets the loaded node model and clears registered component managers.
	 */
	public synchronized void reset() {
		this.node = null;
		this.componentManagers.clear();
	}
	
	/**
	 * Wraps a component model in a {@link ComponentManager} and registers it in
	 * {@link LocalRegistry}.
	 *
	 * @param component the component model to add
	 */
	public void add(Component component) {
		ComponentManager cm = new ComponentManager(component);
		componentManagers.add(cm);
		LocalRegistry.getInstance().register(component.getQualifiedName(), cm);
	}
	
	/**
	 * Resolves dependencies for all registered local {@link ComponentManager}s.
	 */
	public void resolveDependencies() {
		
		for (ComponentManager cm : componentManagers) {
			cm.resolveDependencies();
		}
	}
		
	/**
	 * Starts all managed components configured with {@code autostart=true}.
	 */
	public void doAutostart() {
		
		for (ComponentManager cm : componentManagers) {
			if (cm.getModel().isAutostart()) {
				cm.start();
			}
		}
	}
	
	/**
	 * Returns the loaded {@link Node} model.
	 *
	 * @return the node model, or {@code null} if not loaded
	 */
	public Node getNode() {
		return node;
	}
	
	/**
	 * Returns all local {@link ComponentManager} instances registered on this node.
	 *
	 * @return the list of component managers
	 */
	public List<ComponentManager> getComponentManagers() {
		return componentManagers;
	}
}
