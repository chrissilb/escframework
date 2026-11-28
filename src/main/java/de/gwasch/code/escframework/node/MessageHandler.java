package de.gwasch.code.escframework.node;

/**
 * Callback interface for handling incoming remote messages.
 */
public interface MessageHandler {

	/**
	 * Processes a received message object.
	 *
	 * @param message the received message
	 */
	void treatMessage(Object message);
}
