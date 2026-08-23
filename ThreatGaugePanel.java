// src/main/java/com/soc/ui/ThreatGaugePanel.java
package ui;

import javax.swing.*;
import java.awt.*;

public class ThreatGaugePanel extends JPanel {
    private int threatScore = 78; // Dynamic score 0 - 100

    public ThreatGaugePanel() {
        setPreferredSize(new Dimension(240, 200));
        setBackground(new Color(24, 25, 38));
    }

    public void setThreatScore(int score) {
        this.threatScore = Math.max(0, Math.min(100, score));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height) - 40;
        int x = (width - size) / 2;
        int y = (height - size) / 2 + 10;

        // Background Arc
        g2.setStroke(new BasicStroke(14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(40, 42, 54));
        g2.drawArc(x, y, size, size, -30, 240);

        // Dynamic Color calculation based on Threat level
        Color gaugeColor;
        if (threatScore < 40) gaugeColor = new Color(80, 250, 123);      // Green
        else if (threatScore < 70) gaugeColor = new Color(255, 184, 108); // Orange
        else gaugeColor = new Color(255, 85, 85);                         // Red

        // Active Score Arc
        g2.setColor(gaugeColor);
        int angle = (int) (240 * (threatScore / 100.0f));
        g2.drawArc(x, y, size, size, 210 - angle, angle);

        // Center Score Text
        g2.setFont(new Font("JetBrains Mono", Font.BOLD, 30));
        String scoreStr = String.valueOf(threatScore);
        FontMetrics fm = g2.getFontMetrics();
        int textX = (width - fm.stringWidth(scoreStr)) / 2;
        int textY = y + (size / 2) + 5;
        g2.drawString(scoreStr, textX, textY);

        // Subtitle Label
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(new Color(139, 233, 253));
        String level = threatScore > 75 ? "CRITICAL THREAT" : (threatScore > 40 ? "ELEVATED RISK" : "SECURE STATUS");
        FontMetrics fmSub = g2.getFontMetrics();
        g2.drawString(level, (width - fmSub.stringWidth(level)) / 2, textY + 22);

        g2.dispose();
    }
}