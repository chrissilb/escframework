package de.gwasch.code.escframework.node;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.gwasch.code.escframework.components.events.InvocationEvent;
import de.gwasch.code.escframework.events.events.AbstractAction;
import de.gwasch.code.escframework.events.events.MainPushAction;
import de.gwasch.code.escframework.node.registries.ComponentRequest;
import de.gwasch.code.escframework.node.registries.ComponentResponse;
import de.gwasch.code.escframework.node.registries.LifecycleRequest;
import de.gwasch.code.escframework.node.registries.LifecycleResponse;
import de.gwasch.code.escframework.node.registries.LocalRegistry;
import de.gwasch.code.escframework.node.registries.NodeSerializationFilter;

class RemoteAction extends AbstractAction {

	private static final Logger LOG = LoggerFactory.getLogger(RemoteAction.class);
	private static final long serialVersionUID = 1L;
	
	private Socket socket;
	private ObjectInputStream inStream;
	private ObjectOutputStream outStream;
	
	private BlockingQueue<Runnable> queue;

	public RemoteAction(Socket socket, BlockingQueue<Runnable> queue) throws IOException {
		this.socket = socket;
		this.queue = queue;
		outStream = new ObjectOutputStream(socket.getOutputStream());
		outStream.flush();
		inStream = new ObjectInputStream(socket.getInputStream());
		inStream.setObjectInputFilter(NodeSerializationFilter.create());
	}
	
	public RemoteAction clone()  {
		throw new UnsupportedOperationException("RemoteAction cannot be cloned");
	}
	
	public boolean execute() {
		try {
			while (true) {
				Object message = receiveMessage();
				treatMessage(message);
			}
		} catch (EOFException e) {
			LOG.debug("Remote client disconnected: {}", socket);
		} catch (Exception e) {
			LOG.debug("RemoteAction connection loop ended for {}", socket, e);
		} finally {
			disconnect();
		}
		
		return true;
	}
	
	private Object receiveMessage() throws IOException {
		
		Object message = null; 
		
		do {
			try {
				message = inStream.readObject();
			}
			catch (IOException ioe) {
				disconnect();
				throw ioe;
			}
			catch (ClassNotFoundException cne) {
				LOG.warn("Ignoring unknown remote message class", cne);
			}
		}
		while (message == null);
		
		return message;
	}
	
	public void treatMessage(Object message) {
		try {
			if (message instanceof ComponentRequest req) {
				IComponentManager cm = LocalRegistry.getInstance().find(req.getName());
				LifecycleState currentState = cm != null ? cm.getLifecycleState().getValue() : null;
				sendMessage(new ComponentResponse(cm != null, currentState));
			} else if (message instanceof LifecycleRequest req) {
				IComponentManager cm = LocalRegistry.getInstance().find(req.getComponentName());
				if (cm == null) {
					sendMessage(new LifecycleResponse(false, null));
					return;
				}
				if (req.getTargetState() != null) {
					cm.getLifecycleState().setValue(req.getTargetState());
				}
				LifecycleState currentState = cm.getLifecycleState().getValue();
				boolean success = req.getTargetState() == null || currentState == req.getTargetState();
				sendMessage(new LifecycleResponse(success, currentState));
			} else if (message instanceof InvocationEvent ie) {
				MainPushAction mpa = new MainPushAction(queue);
				RemoteInvocationAction ia = new RemoteInvocationAction(this);
				ia.setEvent(ie);
				mpa.setAction(ia);
				mpa.execute();
			}
		} catch (IOException e) {
			LOG.warn("Failed to handle remote message {}", message, e);
		}
	}
	
	public void sendMessage(Object message) throws IOException {
		try {
			outStream.writeObject(message);
			outStream.flush();
		}
		catch(IOException e) {
			disconnect();
			throw e;
		}
	}	

	private void disconnect() {
		try {
			inStream.close();
		}
		catch(IOException ex) {
			LOG.debug("Error closing remote input stream", ex);
		}

		try {
			outStream.close();
		}
		catch(IOException ex) {
			LOG.debug("Error closing remote output stream", ex);
		}

		try {
			socket.close();
		}
		catch(IOException ex) {
			LOG.debug("Error closing remote socket", ex);
		}
	}
}