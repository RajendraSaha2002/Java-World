// src/main/java/com/blockchain/BlockchainVisualiserApp.java
package com.blockchain.blockchain_visualizer;

import com.formdev.flatlaf.FlatDarkLaf;
import core.Block;
import core.CryptoUtils;
import core.Transaction;
import db.BlockchainDAO;
import db.DBConnection;
import ui.BlockDetailPanel;
import ui.BlockchainCanvasPanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BlockchainVisualiserApp extends JFrame {
    private List<Block> chain = new ArrayList<>();
    private final BlockchainCanvasPanel canvasPanel;
    private final BlockDetailPanel detailPanel;
    private final JLabel statusLabel;

    public BlockchainVisualiserApp() {
        setTitle("Blockchain Visualiser & Tamper Simulator // Swing Graphics2D");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1320, 780);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        // Header Bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 25, 38));
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel title = new JLabel("⛓️ LIVE BLOCKCHAIN EXPLORER // MERKLE ROOT & GRAPHICS2D");
        title.setFont(new Font("JetBrains Mono", Font.BOLD, 15));
        title.setForeground(new Color(139, 233, 253));

        JButton reloadBtn = new JButton("🔄 Reset / Reload from PostgreSQL");
        reloadBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        reloadBtn.setBackground(new Color(80, 250, 123));
        reloadBtn.setForeground(new Color(24, 25, 38));
        reloadBtn.addActionListener(e -> loadDataFromDB());

        header.add(title, BorderLayout.WEST);
        header.add(reloadBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Main Layout
        canvasPanel = new BlockchainCanvasPanel();
        detailPanel = new BlockDetailPanel();

        canvasPanel.setOnBlockSelected(detailPanel::displayBlock);
        detailPanel.setOnTamperCallback(this::validateAndRepaintChain);

        JScrollPane canvasScroll = new JScrollPane(canvasPanel);
        canvasScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        canvasScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        canvasScroll.setBorder(null);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, canvasScroll, detailPanel);
        splitPane.setDividerLocation(260);
        add(splitPane, BorderLayout.CENTER);

        // Status Bar
        statusLabel = new JLabel(" Ready | Connected to PostgreSQL (blockchain_db)");
        statusLabel.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        add(statusLabel, BorderLayout.SOUTH);

        loadDataFromDB();
    }

    private void loadDataFromDB() {
        try {
            this.chain = BlockchainDAO.loadBlockchainFromDB();
            validateAndRepaintChain();
            if (!chain.isEmpty()) {
                canvasPanel.setSelectedBlockIndex(0);
                detailPanel.displayBlock(chain.get(0));
            }
            statusLabel.setText(" Successfully loaded " + chain.size() + " blocks from PostgreSQL.");
        } catch (Exception e) {
            statusLabel.setText(" Database Error: " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Failed to connect to PostgreSQL:\n" + e.getMessage(), "Database Connection", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validateAndRepaintChain() {
        boolean broken = false;

        for (int i = 0; i < chain.size(); i++) {
            Block block = chain.get(i);
            block.recalculateMerkleRoot();
            String expectedHash = block.computeExpectedHash();

            // Check if hash matches or if chain linkage from previous block is broken
            if (broken || !expectedHash.equals(block.getHash())) {
                broken = true;
                block.setTampered(true);
            } else if (i > 0 && !block.getPreviousHash().equals(chain.get(i - 1).getHash())) {
                broken = true;
                block.setTampered(true);
            } else {
                block.setTampered(false);
            }
        }

        canvasPanel.setBlockchain(chain);
        if (!chain.isEmpty()) {
            detailPanel.displayBlock(chain.get(0));
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new BlockchainVisualiserApp().setVisible(true));
    }
}