// src/main/java/com/soc/ui/QueryLogPanel.java
package ui;

import db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.regex.Pattern;

public class QueryLogPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private static final Pattern SQLI_PATTERN = Pattern.compile("(?i)(UNION(\\s+ALL)?\\s+SELECT|OR\\s+1=1|WAITFOR\\s+DELAY|SLEEP\\(|DROP\\s+TABLE|--|#|/\\*|BENCHMARK\\()");

    public QueryLogPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(30, 30, 46));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "💾 REAL-TIME QUERY LOG & SQLi PATTERN DETECTOR", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(255, 184, 108)));

        String[] cols = {"ID", "User", "Client IP", "Executed SQL Query", "SQLi Pattern Match", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));

        // Highlight SQLi flagged rows in RED
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = String.valueOf(table.getValueAt(row, 5));
                if ("THREAT FLAGGED".equals(status)) {
                    c.setForeground(new Color(255, 85, 85)); // Neon Red
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(new Color(248, 248, 242));
                    c.setFont(c.getFont().deriveFont(Font.PLAIN));
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        pollLogs();
    }

    public void pollLogs() {
        SwingUtilities.invokeLater(() -> {
            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, db_user, client_ip, raw_query, is_sqli_suspect, threat_pattern FROM query_logs ORDER BY executed_at DESC LIMIT 50")) {

                tableModel.setRowCount(0);
                while (rs.next()) {
                    String query = rs.getString("raw_query");
                    boolean isSuspect = rs.getBoolean("is_sqli_suspect") || SQLI_PATTERN.matcher(query).find();
                    String pattern = rs.getString("threat_pattern");
                    if (pattern == null && isSuspect) pattern = "REGEX MATCH DETECTED";

                    tableModel.addRow(new Object[]{
                            rs.getInt("id"),
                            rs.getString("db_user"),
                            rs.getString("client_ip"),
                            query,
                            isSuspect ? pattern : "None (Clean)",
                            isSuspect ? "THREAT FLAGGED" : "PASS"
                    });
                }
            } catch (Exception ignored) {}
        });
    }
}