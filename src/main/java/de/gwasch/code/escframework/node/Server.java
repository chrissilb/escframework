package de.gwasch.code.escframework.node;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import de.gwasch.code.escframework.events.events.MainPushAction;
import de.gwasch.code.escframework.events.processors.Executor;
import de.gwasch.code.escframework.events.processors.ManagedThread;
import de.gwasch.code.escframework.events.processors.Processor;
import de.gwasch.code.escframework.events.utils.PNBuilder;

public class Server extends Thread {

	public static final int PORT = 98;
	private ServerSocket serverSocket;
	private static BlockingQueue<Runnable> queue;
	
	public Server(int port) throws IOException {
		serverSocket = new ServerSocket(port);
		queue = new LinkedBlockingQueue<>();
	}
	
	public Server() throws IOException {
		this(PORT);
	}
	
	public void run() {
		
		System.out.println("Server started...");
		
		while (true) {
			
			try {
				Socket socket = serverSocket.accept();
				PNBuilder<RemoteAction> pnBuilder = new PNBuilder<>(socket.toString());
				Processor<RemoteAction> p = pnBuilder.add(new ManagedThread<>(new MainPushAction(queue))).add(new Executor<>()).top();
				p.activate();
				RemoteAction ca = new RemoteAction(socket, queue);
				p.process(ca);
			}
			catch(IOException ex) {
				ex.printStackTrace();
			}
		}
	}

	public void main() {
		while(true) {
			Runnable r;
			try {
				r = queue.take();
				r.run();
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			//todo, abbruch handlen
		}
	}
}
