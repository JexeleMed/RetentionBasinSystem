package com.water.common;

/**
 * Interface for handling incoming text messages.
 */
public interface MessageHandler {

    /**
     * Processes a received message and generates a response.
     *
     * @param message The raw message received from the network (e.g., "swd:10").
     * @return The response string to be sent back to the client.
     */
    String handle(String message) throws InterruptedException;
}