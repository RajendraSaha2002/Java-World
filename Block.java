// src/main/java/com/blockchain/core/Block.java
package core;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Block {
    private final int index;
    private String previousHash;
    private final long timestamp;
    private String merkleRoot;
    private String hash;
    private int nonce;
    private final List<Transaction> transactions = new ArrayList<>();
    private boolean isTampered = false;

    public Block(int index, String previousHash, long timestamp, int nonce) {
        this.index = index;
        this.previousHash = previousHash;
        this.timestamp = timestamp;
        this.nonce = nonce;
    }

    public void recalculateMerkleRoot() {
        List<String> txHashes = transactions.stream().map(Transaction::getTxHash).collect(Collectors.toList());
        this.merkleRoot = CryptoUtils.calculateMerkleRoot(txHashes);
    }

    public String computeExpectedHash() {
        return CryptoUtils.sha256(index + previousHash + timestamp + merkleRoot + nonce);
    }

    public int getIndex() { return index; }
    public String getPreviousHash() { return previousHash; }
    public void setPreviousHash(String previousHash) { this.previousHash = previousHash; }
    public long getTimestamp() { return timestamp; }
    public String getMerkleRoot() { return merkleRoot; }
    public void setMerkleRoot(String merkleRoot) { this.merkleRoot = merkleRoot; }
    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }
    public int getNonce() { return nonce; }
    public List<Transaction> getTransactions() { return transactions; }
    public boolean isTampered() { return isTampered; }
    public void setTampered(boolean tampered) { this.isTampered = tampered; }
}