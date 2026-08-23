// src/main/java/com/blockchain/core/CryptoUtils.java
package core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class CryptoUtils {

    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String calculateMerkleRoot(List<String> txHashes) {
        if (txHashes == null || txHashes.isEmpty()) {
            return sha256("");
        }
        List<String> tree = new ArrayList<>(txHashes);
        while (tree.size() > 1) {
            if (tree.size() % 2 != 0) {
                tree.add(tree.get(tree.size() - 1)); // Duplicate last hash if odd
            }
            List<String> newLevel = new ArrayList<>();
            for (int i = 0; i < tree.size(); i += 2) {
                newLevel.add(sha256(tree.get(i) + tree.get(i + 1)));
            }
            tree = newLevel;
        }
        return tree.get(0);
    }
}