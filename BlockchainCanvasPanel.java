// src/main/java/com/blockchain/ui/BlockchainCanvasPanel.java
package ui;

import core.Block;
import core.Transaction;
import core.CryptoUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

public class BlockchainCanvasPanel extends JPanel {
    private List<Block> blockchain = new ArrayList<>();
    private int selectedBlockIndex = 0;
    private Consumer<Block> onBlockSelected;

    private static final int NODE_WIDTH = 190;
    private static final int NODE_HEIGHT = 120;
    private static final int HORIZONTAL_GAP = 70;
    private static final int START_X = 40;
    private static final int START_Y = 50;

    public BlockchainCanvasPanel() {
        setBackground(new Color(24, 25, 38));
        setPreferredSize(new Dimension(1400, 240));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleCanvasClick(e.getX(), e.getY());
            }
        });
    }

    public void setBlockchain(List<Block> chain) {
        this.blockchain = chain;
        int totalWidth = START_X + chain.size() * (NODE_WIDTH + HORIZONTAL_GAP) + 100;
        setPreferredSize(new Dimension(Math.max(totalWidth, 1200), 240));
        revalidate();
        repaint();
    }

    public void setOnBlockSelected(Consumer<Block> callback) {
        this.onBlockSelected = callback;
    }

    public void setSelectedBlockIndex(int index) {
        this.selectedBlockIndex = index;
        repaint();
    }

    private void handleCanvasClick(int mx, int my) {
        for (int i = 0; i < blockchain.size(); i++) {
            int x = START_X + i * (NODE_WIDTH + HORIZONTAL_GAP);
            int y = START_Y;
            if (mx >= x && mx <= x + NODE_WIDTH && my >= y && my <= y + NODE_HEIGHT) {
                selectedBlockIndex = i;
                repaint();
                if (onBlockSelected != null) {
                    onBlockSelected.accept(blockchain.get(i));
                }
                break;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");

        for (int i = 0; i < blockchain.size(); i++) {
            Block block = blockchain.get(i);
            int x = START_X + i * (NODE_WIDTH + HORIZONTAL_GAP);
            int y = START_Y;

            // Draw Connection Arrow to next block
            if (i < blockchain.size() - 1) {
                int arrowStartX = x + NODE_WIDTH;
                int arrowStartY = y + (NODE_HEIGHT / 2);
                int arrowEndX = arrowStartX + HORIZONTAL_GAP;

                g2.setStroke(new BasicStroke(3f));
                g2.setColor(block.isTampered() ? new Color(255, 85, 85) : new Color(98, 114, 164));
                g2.drawLine(arrowStartX, arrowStartY, arrowEndX, arrowStartY);

                // Arrow head
                Polygon arrowHead = new Polygon();
                arrowHead.addPoint(arrowEndX, arrowStartY);
                arrowHead.addPoint(arrowEndX - 10, arrowStartY - 6);
                arrowHead.addPoint(arrowEndX - 10, arrowStartY + 6);
                g2.fill(arrowHead);
            }

            // Node Body
            RoundRectangle2D nodeRect = new RoundRectangle2D.Float(x, y, NODE_WIDTH, NODE_HEIGHT, 16, 16);
            g2.setColor(new Color(40, 42, 54));
            g2.fill(nodeRect);

            // Node Border (Red if tampered, Green if valid, Cyan if selected)
            if (block.isTampered()) {
                g2.setColor(new Color(255, 85, 85)); // Tampered RED
                g2.setStroke(new BasicStroke(3f));
            } else if (i == selectedBlockIndex) {
                g2.setColor(new Color(139, 233, 253)); // Selected CYAN
                g2.setStroke(new BasicStroke(3f));
            } else {
                g2.setColor(new Color(80, 250, 123)); // Valid GREEN
                g2.setStroke(new BasicStroke(1.8f));
            }
            g2.draw(nodeRect);

            // Header Banner
            g2.setFont(new Font("JetBrains Mono", Font.BOLD, 12));
            g2.setColor(block.isTampered() ? new Color(255, 85, 85) : new Color(189, 147, 249));
            g2.drawString("BLOCK #" + block.getIndex() + (i == 0 ? " [GENESIS]" : ""), x + 12, y + 22);

            // Status Badge
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            if (block.isTampered()) {
                g2.setColor(new Color(255, 85, 85));
                g2.drawString("INVALID / TAMPERED", x + 12, y + 42);
            } else {
                g2.setColor(new Color(80, 250, 123));
                g2.drawString("CRYPTOGRAPHICALLY VALID", x + 12, y + 42);
            }

            // Block Details (Monospace snippet)
            g2.setFont(new Font("JetBrains Mono", Font.PLAIN, 10));
            g2.setColor(new Color(248, 248, 242));
            String shortHash = block.getHash() != null && block.getHash().length() >= 12 ?
                    block.getHash().substring(0, 12) + "..." : "Calculating...";
            g2.drawString("Hash: " + shortHash, x + 12, y + 68);

            String shortPrev = block.getPreviousHash() != null && block.getPreviousHash().length() >= 12 ?
                    block.getPreviousHash().substring(0, 12) + "..." : "000000000000...";
            g2.drawString("Prev: " + shortPrev, x + 12, y + 86);

            g2.setColor(new Color(140, 145, 170));
            g2.drawString("Time: " + sdf.format(new Date(block.getTimestamp())), x + 12, y + 104);
        }

        g2.dispose();
    }
}