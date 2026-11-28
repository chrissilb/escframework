package de.gwasch.code.escframework.node.model;

import de.gwasch.code.escframework.node.Server;

/**
 * Configuration model describing a remote registry endpoint with host, port,
 * name, and time-to-live settings.
 */
public class Registry {

	/**
	 * Default time-to-live in milliseconds for registry entries.
	 */
	public static final int DEFAULT_TTL = 10000;
	
	private String name;
	private String host;
	private int port;
	private int ttl;
		
	/**
	 * Constructs a {@code Registry} model with default host, port, and TTL values.
	 */
	public Registry() {
		name = "";
		host = "localhost";
		port = Server.PORT;
		ttl = DEFAULT_TTL;
	}
	
	/**
	 * Returns the registry name.
	 *
	 * @return the registry name
	 */
	public String getName() {
		return name;
	}
	
	/**
	 * Sets the registry name.
	 *
	 * @param name the registry name
	 */
	public void setName(String name) {
		this.name = name;
	}
	
	/**
	 * Returns the remote registry host name or address.
	 *
	 * @return the host name
	 */
	public String getHost() {
		return host;
	}
	
	/**
	 * Sets the remote registry host name or address.
	 *
	 * @param host the host name
	 */
	public void setHost(String host) {
		this.host = host;
	}
	
	/**
	 * Returns the TCP port of the remote registry.
	 *
	 * @return the port number
	 */
	public int getPort() {
		return port;
	}
	
	/**
	 * Sets the TCP port of the remote registry.
	 *
	 * @param port the port number
	 */
	public void setPort(int port) {
		this.port = port;
	}
	
	/**
	 * Returns the entry time-to-live in milliseconds.
	 *
	 * @return the TTL in milliseconds
	 */
	public int getTtl() {
		return ttl;
	}
	
	/**
	 * Sets the entry time-to-live in milliseconds.
	 *
	 * @param ttl the TTL in milliseconds
	 */
	public void setTtl(int ttl) {
		this.ttl = ttl;
	}
}
