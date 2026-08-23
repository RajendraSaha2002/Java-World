// src/main/java/com/malware/ui/ImportTreePanel.java
package ui;

import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class ImportTreePanel extends JPanel {
    private final JTree tree;
    private final DefaultMutableTreeNode root;
    private final DefaultTreeModel treeModel;

    public ImportTreePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(24, 25, 38));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(68, 71, 90)),
                "IMPORT ADDRESS TABLE (IAT TREE)", 0, 0,
                new Font("JetBrains Mono", Font.BOLD, 12), new Color(80, 250, 123)));

        root = new DefaultMutableTreeNode("Import Directory (No Sample Loaded)");
        treeModel = new DefaultTreeModel(root);
        tree = new JTree(treeModel);
        tree.setFont(new Font("JetBrains Mono", Font.PLAIN, 11));
        tree.setBackground(new Color(30, 30, 46));

        add(new JScrollPane(tree), BorderLayout.CENTER);
    }

    public void setImports(Map<String, List<String>> imports) {
        root.removeAllChildren();
        root.setUserObject("Import Directory (" + imports.size() + " DLLs)");

        for (Map.Entry<String, List<String>> entry : imports.entrySet()) {
            DefaultMutableTreeNode dllNode = new DefaultMutableTreeNode("📦 " + entry.getKey());
            for (String func : entry.getValue()) {
                dllNode.add(new DefaultMutableTreeNode("⚡ " + func));
            }
            root.add(dllNode);
        }

        treeModel.reload();
        for (int i = 0; i < tree.getRowCount(); i++) tree.expandRow(i);
    }
}