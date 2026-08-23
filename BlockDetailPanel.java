// src/main/java/com/blockchain/ui/BlockDetailPanel.java
package ui;

import core.Block;
import core.Transaction;
import core.CryptoUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BlockDetailPanel extends JPanel {
    private final JLabel lblIndex = new JLabel("-");
    private final JLabel lblHash = new JLabel("-");
    private final JLabel lblPrevHash = new JLabel("-");
    private final JLabel lblMerkleRoot = new JLabel("-");
    private final JLabel lblNonce = new JLabel("-");
    private final JTable txTable;
    private final DefaultTableModel tableModel;
    private final JButton btnTamper;
    private Block currentBlock;
    private Runnable onTamperCallback;

    public BlockDetailPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(30, 30, 46));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "BLOCK DETAIL & REAL-TIME CRYPTO INSPECTOR", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(139, 233, 253)));

        // Top Metadata Grid
        JPanel metaPanel = new JPanel(new GridLayout(5, 2, 5, 4));
        metaPanel.setBackground(new Color(30, 30, 46));
        metaPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        addMetaRow(metaPanel, "Block Index:", lblIndex);
        addMetaRow(metaPanel, "Current Block Hash:", lblHash);
        addMetaRow(metaPanel, "Previous Block Hash:", lblPrevHash);
        addMetaRow(metaPanel, "Merkle Root Hash:", lblMerkleRoot);
        addMetaRow(metaPanel, "Mining Nonce:", lblNonce);

        add(metaPanel, BorderLayout.NORTH);

        // Center Transaction Table
        String[] cols = {"Tx ID", "Sender Address", "Recipient Address", "Amount (BTC)", "Tx SHA-256 Hash"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        txTable = new JTable(tableModel);
        txTable.setRowHeight(24);
        txTable.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));
        add(new JScrollPane(txTable), BorderLayout.CENTER);

        // Bottom Tamper Button Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(new Color(30, 30, 46));

        btnTamper = new JButton("⚠️ Tamper Selected Block (Modify Tx Amount)");
        btnTamper.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTamper.setBackground(new Color(255, 85, 85));
        btnTamper.setForeground(Color.WHITE);
        btnTamper.addActionListener(e -> triggerTamperAction());

        actionPanel.add(btnTamper);
        add(actionPanel, BorderLayout.SOUTH);
    }

    private void addMetaRow(JPanel panel, String title, JLabel valLabel) {
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 11));
        t.setForeground(new Color(189, 147, 249));
        valLabel.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));
        valLabel.setForeground(new Color(248, 248, 242));
        panel.add(t);
        panel.add(valLabel);
    }

    public void displayBlock(Block block) {
        this.currentBlock = block;
        if (block == null) return;

        lblIndex.setText(String.valueOf(block.getIndex()));
        lblHash.setText(block.getHash());
        lblPrevHash.setText(block.getPreviousHash());
        lblMerkleRoot.setText(block.getMerkleRoot());
        lblNonce.setText(String.valueOf(block.getNonce()));

        tableModel.setRowCount(0);
        for (Transaction tx : block.getTransactions()) {
            tableModel.addRow(new Object[]{
                    tx.getId(),
                    tx.getSender(),
                    tx.getRecipient(),
                    String.format("%.4f", tx.getAmount()),
                    tx.getTxHash()
            });
        }
    }

    private void triggerTamperAction() {
        if (currentBlock == null || currentBlock.getTransactions().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a block with transactions to simulate tampering.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Transaction tx = currentBlock.getTransactions().get(0);
        String input = JOptionPane.showInputDialog(this, "Modify transaction amount to break cryptographic link:", tx.getAmount() + 500.0);
        if (input != null && !input.trim().isEmpty()) {
            try {
                double newAmount = Double.parseDouble(input.trim());
                tx.setAmount(newAmount);
                if (onTamperCallback != null) {
                    onTamperCallback.run();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid amount number entered.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void setOnTamperCallback(Runnable callback) {
        this.onTamperCallback = callback;
    }
}