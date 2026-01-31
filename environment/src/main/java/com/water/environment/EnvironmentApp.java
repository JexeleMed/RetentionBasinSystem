package com.water.environment;

import com.water.common.MessageHandler;
import com.water.common.Protocol;
import com.water.common.SimpleServer;

public class EnvironmentApp {

    private static final int MY_PORT = 7070;

    public static void main(String[] args) {
        // 1. Create simulation
        WeatherSimulator simulator = new WeatherSimulator();

        // 2. Network configuration
        MessageHandler handler = (message) -> {
            String[] parts = message.split(Protocol.SEPARATOR);
            String command = parts[0];

            try {
                switch (command) {
                    // Protocol: ars:port,host
                    case Protocol.ASSIGN_RIVER_SECTION:
                        if (parts.length < 2) return "ERROR";
                        String[] argsList = parts[1].split(Protocol.ARG_SEPARATOR);

                        int rPort = Integer.parseInt(argsList[0]);
                        String rHost = argsList[1];

                        simulator.registerRiver(rHost, rPort);
                        return "OK";

                    default:
                        return "ERROR: Unknown command";
                }
            } catch (Exception e) {
                return "ERROR: " + e.getMessage();
            }
        };

        // 3. Start server
        SimpleServer server = new SimpleServer(MY_PORT, handler);
        new Thread(server).start();
        System.out.println("Environment Server running on port " + MY_PORT);

        // 4. Start simulation
        new Thread(simulator).start();
    }
}