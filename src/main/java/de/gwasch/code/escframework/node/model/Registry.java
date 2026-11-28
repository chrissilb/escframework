package de.gwasch.code.escframework.node.model;

import de.gwasch.code.escframework.node.Server;

public class Registry {

	public static final int DEFAULT_TTL = 10000;
	
	private String name;
	private String host;
	private int port;
	private int ttl;
		
	public Registry() {
		name = "";
		host = "localhost";
		port = Server.PORT;
		ttl = DEFAULT_TTL;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public String getHost() {
		return host;
	}
	
	public void setHost(String host) {
		this.host = host;
	}
	
	public int getPort() {
		return port;
	}
	
	public void setPort(int port) {
		this.port = port;
	}
	
	public int getTtl() {
		return ttl;
	}
	
	public void setTtl(int ttl) {
		this.ttl = ttl;
	}
}
