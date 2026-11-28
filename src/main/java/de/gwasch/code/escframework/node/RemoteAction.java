package de.gwasch.code.escframework.node;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

import de.gwasch.code.escframework.components.events.InvocationEvent;
import de.gwasch.code.escframework.events.events.AbstractAction;
import de.gwasch.code.escframework.events.events.MainPushAction;

class RemoteAction extends AbstractAction {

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
	}
	
	public RemoteAction clone()  {
		//todo
		return null;
	}
	
	public boolean execute() {
		try {
			while (true) {
				Object message = receiveMessage();
				treatMessage(message);
			}
		}
		catch (Exception e) {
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
			catch (ClassNotFoundException cne) {}
		}
		while (message != null);
		
		return message;
	}
	
	public void treatMessage(Object message) {
		
		MainPushAction mpa = new MainPushAction(queue);
		RemoteInvocationAction ia = new RemoteInvocationAction(this);
		
		if (message instanceof InvocationEvent) {
			InvocationEvent ie = (InvocationEvent)message;
			ia.setEvent(ie);
			mpa.setAction(ia);
			mpa.execute();	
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
		catch(IOException ex) {}

		try {
			outStream.close();
		}
		catch(IOException ex) {}

		try {
			socket.close();
		}
		catch(IOException ex) {}
	}
}