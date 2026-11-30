package com.example.myapplication;
import java.util.Date;

public class Transaction {
    private String tid;
    private String senderPhone;
    private String receiverPhone; // Yahan receiverPhone kar dein
    private double amount;
    private String type;
    private Date timestamp;

    public Transaction() {}

    public String getTid() { return tid; }
    public void setTid(String tid) { this.tid = tid; }

    public String getSenderPhone() { return senderPhone; }
    public void setSenderPhone(String senderPhone) { this.senderPhone = senderPhone; }

    // Adapter ki zaroorat ke liye helper method ya direct getter
    public String getReceiverInfo() {
        return receiverPhone;
    }

    public String getReceiverPhone() { return receiverPhone; }
    public void setReceiverPhone(String receiverPhone) { this.receiverPhone = receiverPhone; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}