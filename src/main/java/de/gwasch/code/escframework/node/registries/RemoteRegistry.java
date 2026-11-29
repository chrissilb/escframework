package de.gwasch.code.escframework.node.registries;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.gwasch.code.escframework.node.IComponentManager;
import de.gwasch.code.escframework.node.RemoteComponentManager;
import de.gwasch.code.escframework.node.exceptions.RemoteException;

/**
 * Client-side proxy registry communicating over TCP sockets with a remote node
 * to look up and interact with remote {@link IComponentManager} instances.
 */
public class RemoteRegistry implements AutoCloseable {

	private static final Logger LOG = LoggerFactory.getLogger(RemoteRegistry.class);
	/**
	 * Default socket connect and read timeout in milliseconds.
	 */
	public static final int DEFAULT_TIMEOUT_MS = 5000;

	private final String host;
	private final int port;
	private final int timeoutMs;
	
	private Socket socket;
	private ObjectInputStream inStream;
	private ObjectOutputStream outStream;
	
	private final Map<String, IComponentManager> componentManagers;
		
	/**
	 * Constructs a {@code RemoteRegistry} targeting the specified host and port
	 * with {@link #DEFAULT_TIMEOUT_MS}.
	 *
	 * @param host the remote host name or address
	 * @param port the remote TCP port
	 */
	public RemoteRegistry(String host, int port) {
		this(host, port, DEFAULT_TIMEOUT_MS);
	}

	/**
	 * Constructs a {@code RemoteRegistry} targeting the specified host, port, and
	 * socket timeout.
	 *
	 * @param host      the remote host name or address
	 * @param port      the remote TCP port
	 * @param timeoutMs connect and read timeout in milliseconds
	 */
	public RemoteRegistry(String host, int port, int timeoutMs) {
		this.host = host;
		this.port = port;
		this.timeoutMs = timeoutMs;
		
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
	public synchronized void register(String name, IComponentManager cm) {
		componentManagers.put(name, cm);
	}
	
	/**
	 * Sends a serializable request to the remote node and waits for its response.
	 *
	 * @param request the serializable request message
	 * @return the deserialized response message
	 * @throws RemoteException if connecting to or communicating with the remote node fails
	 */
	public synchronized Object sendRequest(Serializable request) throws RemoteException {
		try {
			if (socket == null || socket.isClosed()) {
				connect();
			}
			outStream.writeObject(request);
			outStream.flush();
			return inStream.readObject();
		} catch (Exception e) {
			close();
			throw new RemoteException(e);
		}
	}

	/**
	 * Finds a remote component manager by qualified name, querying the remote node
	 * if not yet cached.
	 *
	 * @param name the qualified component name
	 * @return a {@link RemoteComponentManager} if available, or {@code null} otherwise
	 * @throws RemoteException if connecting to or communicating with the remote node fails
	 */
	public synchronized IComponentManager find(String name) throws RemoteException {
		IComponentManager cm = componentManagers.get(name);
		if (cm != null) {
			return cm;
		}
		ComponentResponse ces = (ComponentResponse) sendRequest(new ComponentRequest(name));
		if (ces.isAvailable()) {
			RemoteComponentManager rcm = new RemoteComponentManager(this, name, ces.getCurrentState());
			componentManagers.put(name, rcm);
			return rcm;
		}
		return null;
	}
	
	/**
	 * Opens the socket connection and initializes the filtered object streams to the remote node.
	 *
	 * @throws UnknownHostException if the configured host cannot be resolved
	 * @throws IOException          if opening the socket or object streams fails
	 */
	public synchronized void connect() throws UnknownHostException, IOException {
		socket = new Socket();
		socket.connect(new InetSocketAddress(host, port), timeoutMs);
		socket.setSoTimeout(timeoutMs);
		outStream = new ObjectOutputStream(socket.getOutputStream());
		outStream.flush();
		inStream = new ObjectInputStream(socket.getInputStream());
		inStream.setObjectInputFilter(NodeSerializationFilter.create());
	}

	/**
	 * Closes any open socket and object streams held by this registry.
	 */
	@Override
	public synchronized void close() {
		if (inStream != null) {
			try {
				inStream.close();
			} catch (IOException e) {
				LOG.debug("Error closing remote registry input stream", e);
			}
			inStream = null;
		}
		if (outStream != null) {
			try {
				outStream.close();
			} catch (IOException e) {
				LOG.debug("Error closing remote registry output stream", e);
			}
			outStream = null;
		}
		if (socket != null) {
			try {
				socket.close();
			} catch (IOException e) {
				LOG.debug("Error closing remote registry socket", e);
			}
			socket = null;
		}
	}
}
