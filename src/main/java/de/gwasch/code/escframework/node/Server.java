package de.gwasch.code.escframework.node;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.gwasch.code.escframework.events.events.MainPushAction;
import de.gwasch.code.escframework.events.processors.Executor;
import de.gwasch.code.escframework.events.processors.ManagedThread;
import de.gwasch.code.escframework.events.processors.Processor;
import de.gwasch.code.escframework.events.utils.PNBuilder;

/**
 * Socket server thread accepting remote node connections and dispatching
 * incoming requests through a {@link RemoteAction} processor network.
 */
public class Server extends Thread {

	private static final Logger LOG = LoggerFactory.getLogger(Server.class);

	/**
	 * Default TCP port used when no port is specified.
	 */
	public static final int PORT = 98;
	private ServerSocket serverSocket;
	private static BlockingQueue<Runnable> queue;
	
	/**
	 * Constructs a {@code Server} bound to the given TCP port.
	 *
	 * @param port the port to listen on
	 * @throws IOException if opening the server socket fails
	 */
	public Server(int port) throws IOException {
		serverSocket = new ServerSocket(port);
		queue = new LinkedBlockingQueue<>();
	}
	
	/**
	 * Constructs a {@code Server} bound to the default {@link #PORT}.
	 *
	 * @throws IOException if opening the server socket fails
	 */
	public Server() throws IOException {
		this(PORT);
	}
	
	public void run() {
		
		LOG.info("Server started...");
		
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
				LOG.error("Failed to accept or initialize client connection", ex);
			}
		}
	}

	/**
	 * Runs the main event loop executing queued {@link Runnable} tasks from
	 * client handler threads.
	 */
	public void main() {
		while(true) {
			Runnable r;
			try {
				r = queue.take();
				r.run();
			} catch (InterruptedException e) {
				LOG.warn("Server main loop interrupted", e);
				Thread.currentThread().interrupt();
				break;
			}
			//todo, abbruch handlen
		}
	}
}
