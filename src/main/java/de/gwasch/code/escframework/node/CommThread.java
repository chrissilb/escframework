//package de.gwasch.code.escframework.node;
//import java.io.IOException;
//import java.io.ObjectInputStream;
//import java.io.ObjectOutputStream;
//import java.io.Serializable;
//import java.net.Socket;
//
//
//
//public class CommThread extends Thread {
//	
//	private Socket socket;
//	private ObjectInputStream inStream;
//	private ObjectOutputStream outStream;
//	private MessageHandler messageHandler;
//	
//	public CommThread(Socket socket, MessageHandler mh) throws IOException {
//		this.socket = socket;
//		messageHandler = mh;
//		outStream = new ObjectOutputStream(socket.getOutputStream());
//		outStream.flush();
//		inStream = new ObjectInputStream(socket.getInputStream());
//	}
//	
//	public void run() {
//	
//		try {
//			while (true) {
//				Object message = receiveMessage();
//				messageHandler.treatMessage(message);
//			}
//		}
//		catch (Exception e) {
//		}
//	}
//	
//	private Object receiveMessage() throws IOException {
//		
//		Object message = null; 
//		
//		do {
//			try {
//				message = inStream.readObject();
//			}
//			catch (IOException ioe) {
//				disconnect();
//				throw ioe;
//			}
//			catch (ClassNotFoundException cne) {}
//		}
//		while (message != null);
//		
//		return message;
//	}
//	
//	public void sendMessage(Object message) throws IOException {
//		try {
//			outStream.writeObject(message);
//			outStream.flush();
//		}
//		catch(IOException e) {
//			disconnect();
//			throw e;
//		}
//	}	
//	
//	private void disconnect() {
//		try {
//			inStream.close();
//		}
//		catch(IOException ex) {}
//
//		try {
//			outStream.close();
//		}
//		catch(IOException ex) {}
//
//		try {
//			socket.close();
//		}
//		catch(IOException ex) {}
//	}
//}