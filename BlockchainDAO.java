// src/main/java/com/blockchain/db/BlockchainDAO.java
package db;

import core.Block;
import core.Transaction;
import core.CryptoUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BlockchainDAO {

    public static List<Block> loadBlockchainFromDB() throws SQLException {
        List<Block> chain = new ArrayList<>();
        String blockSql = "SELECT block_index, previous_hash, timestamp_ms, merkle_root, block_hash, nonce FROM blockchain_blocks ORDER BY block_index ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(blockSql)) {

            while (rs.next()) {
                Block block = new Block(
                        rs.getInt("block_index"),
                        rs.getString("previous_hash"),
                        rs.getLong("timestamp_ms"),
                        rs.getInt("nonce")
                );
                block.setMerkleRoot(rs.getString("merkle_root"));
                block.setHash(rs.getString("block_hash"));
                chain.add(block);
            }
        }

        String txSql = "SELECT id, block_index, sender, recipient, amount FROM block_transactions ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(txSql)) {

            while (rs.next()) {
                int blockIdx = rs.getInt("block_index");
                if (blockIdx >= 0 && blockIdx < chain.size()) {
                    Transaction tx = new Transaction(
                            rs.getInt("id"),
                            rs.getString("sender"),
                            rs.getString("recipient"),
                            rs.getDouble("amount")
                    );
                    chain.get(blockIdx).getTransactions().add(tx);
                }
            }
        }
        return chain;
    }
}