// src/main/java/com/malware/ui/HexViewerPanel.java
package ui;

import javax.swing.*;
import java.awt.*;

public class HexViewerPanel extends JPanel {
    private final JTextArea hexTextArea;
    private byte[] data;

    public HexViewerPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(24, 25, 38));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "SYNCHRONIZED HEX DUMP (Raw Byte Inspector)", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(139, 233, 253)));

        hexTextArea = new JTextArea();
        hexTextArea.setEditable(false);
        hexTextArea.setBackground(new Color(30, 30, 46));
        hexTextArea.setForeground(new Color(248, 248, 242));
        hexTextArea.setFont(new Font("JetBrains Mono", Font.PLAIN, 12));
        hexTextArea.setMargin(new Insets(5, 10, 5, 10));

        JScrollPane scrollPane = new JScrollPane(hexTextArea);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void loadHexData(byte[] bytes) {
        this.data = bytes;
        if (bytes == null) {
            hexTextArea.setText("");
            return;
        }

        StringBuilder sb = new StringBuilder();
        int maxBytes = Math.min(bytes.length, 64 * 1024); // Render up to first 64KB for responsiveness

        for (int i = 0; i < maxBytes; i += 16) {
            sb.append(String.format("%08X  ", i));

            // Hex Bytes
            for (int j = 0; j < 16; j++) {
                if (i + j < maxBytes) {
                    sb.append(String.format("%02X ", bytes[i + j]));
                } else {
                    sb.append("   ");
                }
                if (j == 7) sb.append(" ");
            }

            sb.append(" |");
            // ASCII Representation
            for (int j = 0; j < 16 && (i + j) < maxBytes; j++) {
                byte b = bytes[i + j];
                sb.append((b >= 32 && b <= 126) ? (char) b : '.');
            }
            sb.append("|\n");
        }

        if (bytes.length > maxBytes) {
            sb.append("\n[... Truncated for display performance ...]");
        }

        hexTextArea.setText(sb.toString());
        hexTextArea.setCaretPosition(0);
    }

    public void scrollToOffset(long byteOffset) {
        if (data == null || byteOffset < 0) return;
        try {
            int lineIndex = (int) (byteOffset / 16);
            int startOffset = hexTextArea.getLineStartOffset(Math.min(lineIndex, hexTextArea.getLineCount() - 1));
            hexTextArea.setCaretPosition(startOffset);
            hexTextArea.requestFocusInWindow();
        } catch (Exception ignored) {}
    }
}