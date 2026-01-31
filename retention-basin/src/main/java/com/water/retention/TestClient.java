package com.water.retention;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

/**
 * A simple client to test our Server manually.
 * Usage: Run RetentionBasinApp first, then run this TestClient.
 */
public class TestClient {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 9090;

        System.out.println("Connecting to " + host + ":" + port + "...");
        System.out.println("Type commands (e.g., 'swd:50', 'gfp'). Type 'exit' to quit.");

        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             Scanner console = new Scanner(System.in)) {

            System.out.println("Connected! Ready to send commands.");

            while (true) {
                System.out.print("> ");
                String command = console.nextLine();

                if ("exit".equalsIgnoreCase(command)) {
                    break;
                }

                // 1. Send to server
                out.println(command);

                // 2. Read response
                String response = in.readLine();
                System.out.println("Server response: " + response);
            }

        } catch (Exception e) {
            System.err.println("Client error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}