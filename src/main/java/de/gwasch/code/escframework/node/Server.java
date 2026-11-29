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
	private static final Runnable SHUTDOWN_SENTINEL = () -> {};

	/**
	 * Default TCP port used when no port is specified.
	 */
	public static final int PORT = 98;
	private final ServerSocket serverSocket;
	private final BlockingQueue<Runnable> queue;
	private volatile boolean running;
	
	/**
	 * Constructs a {@code Server} bound to the given TCP port.
	 *
	 * @param port the port to listen on
	 * @throws IOException if opening the server socket fails
	 */
	public Server(int port) throws IOException {
		serverSocket = new ServerSocket(port);
		queue = new LinkedBlockingQueue<>();
		running = true;
	}
	
	/**
	 * Constructs a {@code Server} bound to the default {@link #PORT}.
	 *
	 * @throws IOException if opening the server socket fails
	 */
	public Server() throws IOException {
		this(PORT);
	}

	/**
	 * Returns the actual TCP port this server socket is bound to.
	 *
	 * @return the local TCP port
	 */
	public int getLocalPort() {
		return serverSocket.getLocalPort();
	}

	/**
	 * Stops the server accept loop and main processing loop cleanly.
	 */
	public void shutdown() {
		running = false;
		try {
			serverSocket.close();
		} catch (IOException ex) {
			LOG.debug("Error closing server socket during shutdown", ex);
		}
		queue.offer(SHUTDOWN_SENTINEL);
	}
	
	public void run() {
		
		LOG.info("Server started on port {}...", getLocalPort());
		
		while (running) {
			
			try {
				Socket socket = serverSocket.accept();
				PNBuilder<RemoteAction> pnBuilder = new PNBuilder<>(socket.toString());
				Processor<RemoteAction> p = pnBuilder.add(new ManagedThread<>(new MainPushAction(queue))).add(new Executor<>()).top();
				p.activate();
				RemoteAction ca = new RemoteAction(socket, queue);
				p.process(ca);
			}
			catch(IOException ex) {
				if (running) {
					LOG.error("Failed to accept or initialize client connection", ex);
				}
			}
		}
	}

	/**
	 * Runs the main event loop executing queued {@link Runnable} tasks from
	 * client handler threads.
	 */
	public void main() {
		while (running) {
			Runnable r;
			try {
				r = queue.take();
				if (r == SHUTDOWN_SENTINEL || !running) {
					break;
				}
				r.run();
			} catch (InterruptedException e) {
				LOG.warn("Server main loop interrupted", e);
				Thread.currentThread().interrupt();
				break;
			}
		}
	}
}
