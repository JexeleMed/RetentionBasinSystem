package com.water.sea;

import com.water.common.BaseComponent;
import interfaces.IRetensionBasin;
import interfaces.IRiverSection;
import interfaces.ITailor;

import javax.swing.*;
import java.awt.*;
import java.rmi.RemoteException;

// Implements both interfaces to act as a universal sink (for Rivers or Basins).
public class SeaAppRMI extends BaseComponent implements IRetensionBasin, IRiverSection {

    private long totalWaterReceived = 0;
    private final SeaView view;

    public SeaAppRMI(String name) throws RemoteException {
        super(name);
        this.view = new SeaView(name);
    }

    // =========================================================
    // SCENARIO 1: River flows into Sea (Acting as Basin)
    // =========================================================
    @Override
    public void setWaterInflow(int waterInflow, IRiverSection irs) throws RemoteException {
        String source = (irs != null) ? irs.getName() : "Unknown";
        acceptWater(waterInflow, "River: " + source);
    }

    // =========================================================
    // SCENARIO 2: Basin discharges to Sea (Acting as River)
    // =========================================================
    @Override
    public void setRealDischarge(int realDischarge) throws RemoteException {
        // No source reference in parameter, but we know it's a discharge
        acceptWater(realDischarge, "Discharge from Basin");
    }

    // Helper method to update GUI
    private void acceptWater(int amount, String sourceDescription) {
        if (amount <= 0) return;

        synchronized (this) {
            totalWaterReceived += amount;
        }
        view.update(totalWaterReceived, amount, sourceDescription);
    }

    // =========================================================
    // Ignored methods (The Sea has infinite capacity)
    // =========================================================
    @Override public int getWaterDischarge() throws RemoteException { return 0; }
    @Override public long getFillingPercentage() throws RemoteException { return 0; }
    @Override public void setWaterDischarge(int d) throws RemoteException {}
    @Override public void assignRiverSection(IRiverSection irs) throws RemoteException {}

    @Override public void setRainfall(int r) throws RemoteException {
        acceptWater(r, "Rain over sea");
    }
    @Override public void assignRetensionBasin(IRetensionBasin irb) throws RemoteException {}


    // =========================================================
    // GUI Class
    // =========================================================
    static class SeaView extends JFrame {
        private final JLabel totalLabel;
        private final JLabel currentInflowLabel;
        private final JLabel sourceLabel;

        public SeaView(String title) {
            setTitle("The Sea: " + title);
            setSize(400, 350);
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setLayout(new BorderLayout());
            getContentPane().setBackground(new Color(0, 50, 150));

            totalLabel = new JLabel("Total Water: 0 m3", SwingConstants.CENTER);
            totalLabel.setFont(new Font("Arial", Font.BOLD, 24));
            totalLabel.setForeground(Color.WHITE);
            add(totalLabel, BorderLayout.CENTER);

            JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
            bottomPanel.setOpaque(false);

            currentInflowLabel = new JLabel("Current Inflow: 0 m3/s", SwingConstants.CENTER);
            currentInflowLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
            currentInflowLabel.setForeground(Color.CYAN);
            bottomPanel.add(currentInflowLabel);

            sourceLabel = new JLabel("Source: ---", SwingConstants.CENTER);
            sourceLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
            sourceLabel.setForeground(Color.LIGHT_GRAY);
            bottomPanel.add(sourceLabel);

            add(bottomPanel, BorderLayout.SOUTH);
            setLocationRelativeTo(null);
            setVisible(true);
        }

        public void update(long total, int currentInflow, String source) {
            SwingUtilities.invokeLater(() -> {
                totalLabel.setText("Total Water: " + total + " m3");
                currentInflowLabel.setText("Inflow: " + currentInflow + " m3/s");
                sourceLabel.setText("Source: " + source);
            });
        }
    }

    // --- MAIN ---
    public static void main(String[] args) {
        try {
            String myName = (args.length > 0) ? args[0] : "Sea";

            // 1. Connect to Tailor (with retry)
            ITailor tailor = BaseComponent.getTailorWithRetry("localhost", 1099);

            // 2. Register Sea
            SeaAppRMI sea = new SeaAppRMI(myName);
            tailor.register(myName, sea);

            System.out.println(">>> SEA READY (" + myName + ").");

        } catch (Exception e) { e.printStackTrace(); }
    }
}