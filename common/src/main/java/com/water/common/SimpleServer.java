package com.water.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * A TCP server.
 */
public class SimpleServer implements Runnable {

    private final int port;
    private final MessageHandler handler;
    private boolean isRunning;

    /**
     * @param port The port number to listen on.
     * @param handler The strategy for handling incoming messages.
     */
    public SimpleServer(int port, MessageHandler handler) {
        this.port = port;
        this.handler = handler;
        this.isRunning = true;
    }

    @Override
    public void run() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port: " + port);

            while (isRunning) {
                Socket clientSocket = serverSocket.accept();

                new Thread(() -> handleClient(clientSocket)).start();
            }

        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleClient(Socket clientSocket) {
        try (
                clientSocket;
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))
        ) {
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("[Server " + port + "] Received: " + inputLine);

                String response = handler.handle(inputLine);

                if (response != null) {
                    out.println(response);
                    System.out.println("[Server " + port + "] Sent: " + response);
                }
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Client connection error: " + e.getMessage());
        }
    }
    public void stop() {
        this.isRunning = false;
    }
}