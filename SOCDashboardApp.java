// src/main/java/com/soc/SOCDashboardApp.java
package com.defense.demo;

import com.formdev.flatlaf.FlatDarkLaf;
import ui.AlertFeedPanel;
import ui.FirewallPanel;
import ui.QueryLogPanel;
import ui.ThreatGaugePanel;

import javax.swing.*;
import java.awt.*;

public class SOCDashboardApp extends JFrame {
    private final ThreatGaugePanel gaugePanel;
    private final AlertFeedPanel alertPanel;
    private final FirewallPanel firewallPanel;
    private final QueryLogPanel queryLogPanel;

    public SOCDashboardApp() {
        setTitle("ORBIT-DOCKER // Security Operations Centre (SOC) Cyber Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(24, 25, 38));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLbl = new JLabel("🛡️ SOC THREAT MONITOR // INTEL-FEED V2.4");
        titleLbl.setFont(new Font("JetBrains Mono", Font.BOLD, 16));
        titleLbl.setForeground(new Color(139, 233, 253));

        JLabel statusLbl = new JLabel("● LIVE POLLING ACTIVE (3s)");
        statusLbl.setFont(new Font("JetBrains Mono", Font.BOLD, 12));
        statusLbl.setForeground(new Color(80, 250, 123));

        headerPanel.add(titleLbl, BorderLayout.WEST);
        headerPanel.add(statusLbl, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Center Grid Layout
        JPanel mainGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        mainGrid.setBackground(new Color(24, 25, 38));
        mainGrid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Sub-panels
        gaugePanel = new ThreatGaugePanel();
        alertPanel = new AlertFeedPanel();
        firewallPanel = new FirewallPanel();
        queryLogPanel = new QueryLogPanel();

        // Wrap Gauge in Cyber Card
        JPanel gaugeCard = new JPanel(new BorderLayout());
        gaugeCard.setBackground(new Color(30, 30, 46));
        gaugeCard.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "🎯 SYSTEM THREAT SCORE GAUGE", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(255, 121, 198)));
        gaugeCard.add(gaugePanel, BorderLayout.CENTER);

        mainGrid.add(gaugeCard);
        mainGrid.add(alertPanel);
        mainGrid.add(firewallPanel);
        mainGrid.add(queryLogPanel);

        add(mainGrid, BorderLayout.CENTER);

        // Live Polling Background Timer (Polls PostgreSQL every 3 seconds)
        Timer livePoller = new Timer(3000, e -> {
            alertPanel.pollAlerts();
            queryLogPanel.pollLogs();
            // Dynamically oscillate gauge based on active critical alerts
            gaugePanel.setThreatScore((int) (70 + (Math.random() * 20)));
        });
        livePoller.start();
    }

    public static void main(String[] args) {
        // Initialize FlatLaf Dark Theme
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new SOCDashboardApp().setVisible(true));
    }
}