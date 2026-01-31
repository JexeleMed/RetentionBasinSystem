package com.water.retention;

import javax.swing.*;
import java.awt.*;

public class BasinView extends JFrame {

    private final JProgressBar levelBar;
    private final JLabel statusLabel;
    private final long maxCapacity;

    public BasinView(long maxCapacity, int port) {
        this.maxCapacity = maxCapacity;

        setTitle("Retention Basin (Port: " + port + ")");
        setSize(350, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header
        JLabel header = new JLabel("Water Level Simulator", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(header, BorderLayout.NORTH);

        // Progress Bar (The Tank)
        levelBar = new JProgressBar(SwingConstants.VERTICAL, 0, (int) maxCapacity);
        levelBar.setStringPainted(true);
        levelBar.setForeground(new Color(50, 150, 255));
        levelBar.setBackground(Color.WHITE);
        add(levelBar, BorderLayout.CENTER);

        // Status Footer
        statusLabel = new JLabel("Waiting for data...", SwingConstants.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(statusLabel, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void update(double currentVolume, int inflow, int discharge) {
        SwingUtilities.invokeLater(() -> {
            // 1. Update the bar visual length
            levelBar.setValue((int) currentVolume);

            // 2. Update the text label
            double percent = (currentVolume / (double) maxCapacity) * 100;

            // Format: "5000 / 10000 m3 (50%)"
            String text = String.format("%.0f / %d m3 (%.1f%%)", currentVolume, maxCapacity, percent);
            levelBar.setString(text);

            // 3. Dynamic Coloring
            if (percent > 85) {
                levelBar.setForeground(Color.RED); // Critical
            } else if (percent < 15) {
                levelBar.setForeground(Color.ORANGE); // Low
            } else {
                levelBar.setForeground(new Color(50, 150, 255)); // Normal
            }

            statusLabel.setText(String.format("In: %d m3/s | Out: %d m3/s", inflow, discharge));
        });
    }
}