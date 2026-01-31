package com.water.sea;

import com.water.common.MessageHandler;
import com.water.common.Protocol;
import com.water.common.SimpleServer;

import javax.swing.*;
import java.awt.*;

public class SeaApp {

    private static final int MY_PORT = 5050;
    private static long totalWaterReceived = 0;

    public static void main(String[] args) {
        // 1. GUI
        SeaView view = new SeaView();

        // 2. Massage handling
        MessageHandler handler = (message) -> {
            String[] parts = message.split(Protocol.SEPARATOR);
            String command = parts[0];

            try {
                switch (command) {
                    case Protocol.SET_WATER_INFLOW:
                        if (parts.length < 2) return "ERROR";
                        String[] argsList = parts[1].split(Protocol.ARG_SEPARATOR);
                        int inflow = Integer.parseInt(argsList[0]);
                        totalWaterReceived += inflow;
                        view.update(totalWaterReceived, inflow);
                        return "OK";

                    case Protocol.SET_REAL_DISCHARGE:
                        if (parts.length < 2) return "ERROR";
                        int discharge = Integer.parseInt(parts[1]);
                        totalWaterReceived += discharge;
                        view.update(totalWaterReceived, discharge);
                        return "OK";

                    default:
                        return "ERROR: Unknown command";
                }
            } catch (Exception e) {
                return "ERROR: " + e.getMessage();
            }
        };

        // 3. Server start
        SimpleServer server = new SimpleServer(MY_PORT, handler);
        new Thread(server).start();

        System.out.println("The SEA is listening on port " + MY_PORT);
        System.out.println("Ready to swallow rivers...");
    }


    static class SeaView extends JFrame {
        private final JLabel totalLabel;
        private final JLabel currentInflowLabel;

        public SeaView() {
            setTitle("The Sea (Port: " + MY_PORT + ")");
            setSize(400, 300);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout());

            // Background
            getContentPane().setBackground(new Color(0, 50, 150));

            // Main counter
            totalLabel = new JLabel("Total Water: 0 m3", SwingConstants.CENTER);
            totalLabel.setFont(new Font("Arial", Font.BOLD, 24));
            totalLabel.setForeground(Color.WHITE);
            add(totalLabel, BorderLayout.CENTER);

            // Current inflow
            currentInflowLabel = new JLabel("Current Inflow: 0 m3/s", SwingConstants.CENTER);
            currentInflowLabel.setFont(new Font("Monospaced", Font.PLAIN, 16));
            currentInflowLabel.setForeground(Color.CYAN);
            currentInflowLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
            add(currentInflowLabel, BorderLayout.SOUTH);

            setLocationRelativeTo(null);
            setVisible(true);
        }

        public void update(long total, int currentInflow) {
            SwingUtilities.invokeLater(() -> {
                totalLabel.setText("Total Water: " + total + " m3");
                currentInflowLabel.setText("Current Inflow: " + currentInflow + " m3/s");
            });
        }
    }
}