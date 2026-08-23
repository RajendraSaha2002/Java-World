// src/main/java/com/blockchain/core/Transaction.java
package core;

public class Transaction {
    private int id;
    private String sender;
    private String recipient;
    private double amount;
    private String txHash;

    public Transaction(int id, String sender, String recipient, double amount) {
        this.id = id;
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        recalculateHash();
    }

    public void recalculateHash() {
        this.txHash = CryptoUtils.sha256(sender + recipient + amount);
    }

    public int getId() { return id; }
    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; recalculateHash(); }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; recalculateHash(); }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; recalculateHash(); }
    public String getTxHash() { return txHash; }
}