// src/main/java/com/soc/ui/AlertFeedPanel.java
package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class AlertFeedPanel extends JPanel {
    private final JTable alertTable;
    private final DefaultTableModel tableModel;

    public AlertFeedPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(30, 30, 46));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "🚨 LIVE THREAT ALERT FEED (PostgreSQL Real-Time)", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(139, 233, 253)));

        String[] cols = {"ID", "Source IP", "Attack Category", "Severity", "Description", "Timestamp"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        alertTable = new JTable(tableModel);
        alertTable.setRowHeight(24);
        alertTable.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));
        alertTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));

        // Color badge renderer for Severity Column
        alertTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                String sev = String.valueOf(value);
                if ("CRITICAL".equalsIgnoreCase(sev)) {
                    label.setForeground(new Color(255, 85, 85));
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                } else if ("HIGH".equalsIgnoreCase(sev)) {
                    label.setForeground(new Color(255, 184, 108));
                } else if ("MEDIUM".equalsIgnoreCase(sev)) {
                    label.setForeground(new Color(241, 250, 140));
                } else {
                    label.setForeground(new Color(80, 250, 123));
                }
                return label;
            }
        });

        JScrollPane scrollPane = new JScrollPane(alertTable);
        add(scrollPane, BorderLayout.CENTER);
        pollAlerts();
    }

    public void pollAlerts() {
        SwingUtilities.invokeLater(() -> {
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, source_ip, alert_type, severity, description, detected_at FROM soc_alerts ORDER BY detected_at DESC LIMIT 50")) {

                tableModel.setRowCount(0);
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("source_ip"),
                            rs.getString("alert_type"),
                            rs.getString("severity"),
                            rs.getString("description"),
                            rs.getTimestamp("detected_at")
                    });
                }
            } catch (Exception ignored) {}
        });
    }
}