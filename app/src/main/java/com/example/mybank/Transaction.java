package com.example.mybank;

public class Transaction {
    public String transactionId;
    public String senderAccount;
    public String receiverAccount;
    public double amount;
    public long timestamp;

    // Required default constructor for Firebase
    public Transaction() {}

    public Transaction(String transactionId, String senderAccount, String receiverAccount, double amount, long timestamp) {
        this.transactionId = transactionId;
        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.timestamp = timestamp;
    }
}
