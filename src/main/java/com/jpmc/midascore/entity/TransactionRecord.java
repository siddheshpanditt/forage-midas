package com.jpmc.midascore.entity;

import jakarta.persistence.*;

@Entity
public class TransactionRecord {
    
    @Id
    @GeneratedValue
    private Long id;
    
    @Column(nullable = false)
    private float amount;
    
    @ManyToOne
    @JoinColumn(name = "sender_id")
    private UserRecord sender;
    
    @ManyToOne
    @JoinColumn(name = "recipient_id")
    private UserRecord recipient;
    
    @Column
    private float incentiveAmount;
    
    protected TransactionRecord() {
    }
    
    public TransactionRecord(float amount, UserRecord sender, UserRecord recipient) {
        this.amount = amount;
        this.sender = sender;
        this.recipient = recipient;
        this.incentiveAmount = 0;
    }
    
    public Long getId() {
        return id;
    }
    
    public float getAmount() {
        return amount;
    }
    
    public UserRecord getSender() {
        return sender;
    }
    
    public UserRecord getRecipient() {
        return recipient;
    }
    
    public float getIncentiveAmount() {
        return incentiveAmount;
    }
    
    public void setIncentiveAmount(float incentiveAmount) {
        this.incentiveAmount = incentiveAmount;
    }
}