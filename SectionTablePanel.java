// src/main/java/com/malware/ui/SectionTablePanel.java
package ui;

import core.PESection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class SectionTablePanel extends JPanel {
    private final JTable table;
    private final DefaultTableModel tableModel;
    private Consumer<Long> onSectionSelected;

    public SectionTablePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(24, 25, 38));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "PE SECTIONS & SHANNON ENTROPY HEAT-MAP", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(255, 121, 198)));

        String[] cols = {"Section", "Virtual Addr", "Virtual Size", "Raw Offset", "Raw Size", "Entropy", "Threat Assessment"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));

        // Heatmap renderer for Entropy and Status
        table.getColumnModel().getColumn(5).setCellRenderer(new HeatMapCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new HeatMapCellRenderer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                long rawOffset = (long) tableModel.getValueAt(row, 3);
                if (onSectionSelected != null) {
                    onSectionSelected.accept(rawOffset);
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public void setOnSectionSelected(Consumer<Long> callback) {
        this.onSectionSelected = callback;
    }

    public void setSections(List<PESection> sections) {
        tableModel.setRowCount(0);
        for (PESection sec : sections) {
            String verdict = sec.entropy() >= 7.0 ? "🚨 HIGH ENTROPY (PACKED / ENCRYPTED)" :
                    (sec.entropy() >= 6.0 ? "⚠️ SUSPICIOUS COMPRESSION" : "✓ NORMAL EXECUTABLE CODE");
            tableModel.addRow(new Object[]{
                    sec.name(),
                    String.format("0x%08X", sec.virtualAddress()),
                    sec.virtualSize(),
                    sec.rawOffset(),
                    sec.rawSize(),
                    String.format("%.3f", sec.entropy()),
                    verdict
            });
        }
    }

    private static class HeatMapCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            String valStr = String.valueOf(table.getValueAt(row, 5));
            try {
                double ent = Double.parseDouble(valStr);
                if (ent >= 7.0) {
                    c.setForeground(new Color(255, 85, 85)); // Neon Red
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if (ent >= 6.0) {
                    c.setForeground(new Color(255, 184, 108)); // Orange
                } else {
                    c.setForeground(new Color(80, 250, 123)); // Green
                }
            } catch (Exception ignored) {}
            return c;
        }
    }
}