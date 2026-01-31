package com.water.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * A utility class for sending one-off messages to other components.
 */
public class NetworkClient {

    /**
     * Sends a message to a specific host and port and waits for a response.
     * @param host The target hostname (e.g., "localhost")
     * @param port The target port (e.g., 8080)
     * @param message The message to send (e.g., "swi:50")
     * @return The response from the server, or null if connection failed.
     */
    public static String sendRequest(String host, int port, String message) {
        System.out.println("[Client] Sending to " + host + ":" + port + " -> " + message);

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Send message
            out.println(message);

            // Read response
            String response = in.readLine();
            return response;

        } catch (IOException e) {
            System.err.println("[Client] Connection error to " + host + ":" + port + " - " + e.getMessage());
            return null;
        }
    }
}