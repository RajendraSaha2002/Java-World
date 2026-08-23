// src/main/java/com/soc/ui/FirewallPanel.java
package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class FirewallPanel extends JPanel {
    private final JTable ruleTable;
    private final DefaultTableModel tableModel;

    public FirewallPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(30, 30, 46));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "🛡️ FIREWALL POLICIES & LIVE TOGGLES", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(80, 250, 123)));

        String[] cols = {"ID", "Policy Name", "Direction", "IP / CIDR", "Ports", "Action", "Active"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 6 ? Boolean.class : super.getColumnClass(columnIndex);
            }
            @Override
            public boolean isCellEditable(int row, int col) { return col == 6; } // Toggle column only
        };

        ruleTable = new JTable(tableModel);
        ruleTable.setRowHeight(24);
        ruleTable.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));

        // Listener to write rule state changes immediately to PostgreSQL
        tableModel.addTableModelListener(e -> {
            if (e.getColumn() == 6) {
                int row = e.getFirstRow();
                int ruleId = (int) tableModel.getValueAt(row, 0);
                boolean newState = (boolean) tableModel.getValueAt(row, 6);
                updateRuleInDb(ruleId, newState);
            }
        });

        add(new JScrollPane(ruleTable), BorderLayout.CENTER);
        loadRules();
    }

    public void loadRules() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, rule_name, direction, ip_cidr, port_range, action, is_enabled FROM firewall_rules ORDER BY id ASC")) {

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("rule_name"),
                        rs.getString("direction"),
                        rs.getString("ip_cidr"),
                        rs.getString("port_range"),
                        rs.getString("action"),
                        rs.getBoolean("is_enabled")
                });
            }
        } catch (Exception ignored) {}
    }

    private void updateRuleInDb(int id, boolean enabled) {
        new Thread(() -> {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("UPDATE firewall_rules SET is_enabled = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?")) {
                ps.setBoolean(1, enabled);
                ps.setInt(2, id);
                ps.executeUpdate();
            } catch (Exception ignored) {}
        }).start();
    }
}