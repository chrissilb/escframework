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

/**
 * Client-side proxy registry communicating over TCP sockets with a remote node
 * to look up remote {@link IComponentManager} instances.
 */
public class RemoteRegistry {

	private String host;
	private int port;
	
	private Socket socket;
	private ObjectInputStream inStream;
	private ObjectOutputStream outStream;
	
	private Map<String, IComponentManager> componentManagers;
		
	/**
	 * Constructs a {@code RemoteRegistry} targeting the specified host and port.
	 *
	 * @param host the remote host name or address
	 * @param port the remote TCP port
	 */
	public RemoteRegistry(String host, int port) {
		this.host = host;
		this.port = port;
		
		socket = null;
		inStream = null;
		outStream = null;
		
		componentManagers = new HashMap<>();
	}
	
	/**
	 * Caches a component manager under its qualified name in this registry.
	 *
	 * @param name the qualified component name
	 * @param cm   the component manager
	 */
	public void register(String name, IComponentManager cm) {
		componentManagers.put(name, cm);
	}
	
	/**
	 * Finds a remote component manager by qualified name, querying the remote node
	 * if not yet cached.
	 *
	 * @param name the qualified component name
	 * @return a {@link RemoteComponentManager} if available, or {@code null} otherwise
	 * @throws RemoteException if connecting to or communicating with the remote node fails
	 */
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
	
	/**
	 * Opens the socket connection and initializes the object streams to the remote node.
	 *
	 * @throws UnknownHostException if the configured host cannot be resolved
	 * @throws IOException          if opening the socket or object streams fails
	 */
	public void connect() throws UnknownHostException, IOException {
		socket = new Socket(host, port);
		outStream = new ObjectOutputStream(socket.getOutputStream());
		outStream.flush();
		inStream = new ObjectInputStream(socket.getInputStream());
	}
}
