package de.gwasch.code.escframework.node.registries;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

import de.gwasch.code.escframework.node.IComponentManager;
import de.gwasch.code.escframework.node.RemoteComponentManager;
import de.gwasch.code.escframework.node.exceptions.RemoteException;

public class RemoteRegistry {

	private String host;
	private int port;
	
	private Socket socket;
	private ObjectInputStream inStream;
	private ObjectOutputStream outStream;
	
	private Map<String, IComponentManager> componentManagers;
		
	public RemoteRegistry(String host, int port) {
		this.host = host;
		this.port = port;
		
		socket = null;
		inStream = null;
		outStream = null;
		
		componentManagers = new HashMap<>();
	}
	
	public void register(String name, IComponentManager cm) {
		componentManagers.put(name, cm);
	}
	
	public IComponentManager find(String name) throws RemoteException {
				
		IComponentManager cm = componentManagers.get(name);
		if (cm != null) {
			return cm;
		}
		try {
			if (socket == null) {
				connect();
			}
			
			ComponentRequest creq = new ComponentRequest(name);
			outStream.writeObject(creq);
			ComponentResponse ces = (ComponentResponse)inStream.readObject();
			if (ces.isAvailable()) {
				RemoteComponentManager rcm = new RemoteComponentManager(this);
				componentManagers.put(name, rcm);
				return rcm;
			}
		}
		catch (Exception e) {
			throw new RemoteException(e);
		}
		
		return null;
	}
	
	public void connect() throws UnknownHostException, IOException {
		socket = new Socket(host, port);
		outStream = new ObjectOutputStream(socket.getOutputStream());
		outStream.flush();
		inStream = new ObjectInputStream(socket.getInputStream());
	}
}
