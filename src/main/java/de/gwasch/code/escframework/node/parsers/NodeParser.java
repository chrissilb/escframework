package de.gwasch.code.escframework.node.parsers;

import java.io.File;
import java.io.IOException;

import org.jdom2.Document;
import org.jdom2.Element;
import org.jdom2.JDOMException;
import org.jdom2.input.SAXBuilder;

import de.gwasch.code.escframework.node.exceptions.ParseException;
import de.gwasch.code.escframework.node.model.Component;
import de.gwasch.code.escframework.node.model.Dependency;
import de.gwasch.code.escframework.node.model.Node;
import de.gwasch.code.escframework.node.model.Param;
import de.gwasch.code.escframework.node.model.Registry;
import de.gwasch.code.escframework.states.states.DependencyType;

/**
 * XML parser that reads node configuration files (default {@code node.xml})
 * into {@link Node} model graphs.
 */
public class NodeParser {

	private NodeParser() {
	}

	/**
	 * Parses the default {@code node.xml} configuration file in the working directory.
	 *
	 * @return the parsed {@link Node} model
	 * @throws JDOMException if XML parsing fails
	 * @throws IOException   if reading the configuration file fails
	 */
	public static Node parse() throws JDOMException, IOException {
		return parse("node.xml");
	}
	
	/**
	 * Parses the specified XML node configuration file.
	 *
	 * @param fileName the path to the XML configuration file
	 * @return the parsed {@link Node} model
	 * @throws JDOMException if XML parsing fails
	 * @throws IOException   if reading the configuration file fails
	 */
	public static Node parse(String fileName) throws JDOMException, IOException {
		
		SAXBuilder builder = new SAXBuilder();
		Document doc = (Document)builder.build(new File(fileName));
		Element root = doc.getRootElement();
		Node node = new Node();
		
		String nodeName = root.getAttributeValue("name");
		node.setName(nodeName);
		
		String portStr = root.getAttributeValue("port");
		if (portStr != null) {
			int port = Integer.valueOf(portStr);
			node.setPort(port);
		}
		
		String namespace = root.getAttributeValue("path");
		if (namespace != null) {
			node.setPath(namespace);
		}
		
		Element registries = root.getChild("registries");
		
		if (registries != null) {
			for (Element r : registries.getChildren()) {
				Registry registry = new Registry();
				
				String name = r.getAttributeValue("name");
				if (name != null) {
					registry.setName(name);
				}
				
				String host = r.getAttributeValue("host");
				if (host != null) {
					registry.setHost(host);
				}
				
				portStr = r.getAttributeValue("port");
				if (portStr != null) {
					int port = Integer.valueOf(portStr);
					registry.setPort(port);
				}
				
				String ttlStr = r.getAttributeValue("ttl");
				if (ttlStr != null) {
					int ttl = Integer.valueOf(ttlStr);
					registry.setTtl(ttl);
				}
				
				node.addRegistry(registry);
			}
		}
		
		Element components = root.getChild("components");
		
		if (components != null) {
			for (Element c : components.getChildren()) {
				Component component = new Component();
				
				String name = c.getAttributeValue("name");
				component.setName(name);
				
				String source = c.getAttributeValue("source");
				component.setSource(source);
				
				String autostartStr = c.getAttributeValue("autostart");
				if (autostartStr != null) {
					boolean autostart = Boolean.valueOf(autostartStr);
					component.setAutostart(autostart);
				}
				
				Element params = c.getChild("params");
				if (params != null) {
					for (Element p : params.getChildren()) {
						Param param = new Param();
						name = p.getAttributeValue("name");
						param.setName(name);
						
						Object value = getAttributeObject(p, "value");
						param.setValue(value);
						
						component.addParam(param);
					}
				}
				
				Element dependencies = c.getChild("dependencies");
				if (dependencies != null) {			
					for (Element d : dependencies.getChildren()) {
						Dependency dependency = new Dependency();
						String ref = d.getAttributeValue("ref");				
						dependency.setRef(ref);
						
						String typeStr = d.getAttributeValue("startType");
						if (typeStr != null) {
							try {
								DependencyType startType = DependencyType.valueOf(typeStr);
								dependency.setStartType(startType);
							}
							catch (IllegalArgumentException e) {
								throw new ParseException("Illegal start type: " + typeStr);
							}
						}
						
						typeStr = d.getAttributeValue("stopType");
						if (typeStr != null) {
							try {
								DependencyType stopType = DependencyType.valueOf(typeStr);
								dependency.setStopType(stopType);
							}
							catch (IllegalArgumentException e) {
								throw new ParseException("Illegal stop type: " + typeStr);
							}
						}
						
						component.addDependency(dependency);
					}
				}
				
				node.addComponent(component);
			}
		}
			
		return node;
	}
	
	private static Object getAttributeObject(Element element, String name) {
		String strValue = element.getAttributeValue("value");
		
		try {
			int intValue = Integer.valueOf(strValue);
			return intValue;
		}
		catch (NumberFormatException nfe) {
			try {
				double doubleValue = Double.valueOf(strValue);
				return doubleValue;
			}
			catch (NumberFormatException nfe2) {
				return strValue;
			}
		}
	}
	
}
