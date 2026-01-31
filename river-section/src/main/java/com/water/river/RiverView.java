package com.water.river;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RiverView extends JFrame {

    private final RiverPanel canvas;

    public RiverView(int port) {
        setTitle("River Section (Port: " + port + ")");
        setSize(600, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        canvas = new RiverPanel();
        add(canvas);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void update(List<Integer> segments) {
        SwingUtilities.invokeLater(() -> {
            canvas.setSegments(segments);
            canvas.repaint();
        });
    }


    private static class RiverPanel extends JPanel {
        private List<Integer> segments;

        public void setSegments(List<Integer> segments) {
            this.segments = segments;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (segments == null || segments.isEmpty()) return;

            int width = getWidth();
            int height = getHeight();
            int segWidth = width / segments.size();

            // 1. Background
            g.setColor(new Color(220, 220, 220));
            g.fillRect(0, height - 50, width, 20);

            // 2. Water
            for (int i = 0; i < segments.size(); i++) {
                int waterAmount = segments.get(i);

                int x = width - ((i + 1) * segWidth);

                // Height of a tile
                int visualHeight = Math.min((waterAmount / 5), 150);

                if (waterAmount > 0) {
                    g.setColor(new Color(0, 100, 255));

                    int y = height - 50 - visualHeight;
                    g.fillRect(x + 2, y, segWidth - 4, visualHeight);

                    g.setColor(Color.BLACK);
                    g.drawString(String.valueOf(waterAmount), x + (segWidth/2) - 10, y - 5);
                }
            }

            // 3. Arrows and description
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.setColor(new Color(100, 100, 100));

            // Left - source
            g.drawString("SOURCE (Rain)", 10, height - 15);

            // Right - basin
            String labelBasin = " BASIN";
            int labelWidth = g.getFontMetrics().stringWidth(labelBasin);
            g.drawString(labelBasin, width - labelWidth - 10, height - 15);

            g.drawString("---------------- FLOW DIRECTION ---------------->", width/2 - 100, height - 5);
        }
    }
}