package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a financial transaction (income or expense)
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String category;
    private double amount;
    private TransactionType type;
    private LocalDateTime timestamp;
    private String description;
    
    public Transaction(String category, double amount, TransactionType type, String description) {
        this.category = category;
        this.amount = amount;
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.description = description;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public TransactionType getType() {
        return type;
    }
    
    public void setType(TransactionType type) {
        this.type = type;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s: %.2f - %s (%s)", 
            timestamp.toLocalDate(), 
            type, 
            amount, 
            category,
            description != null ? description : "");
    }
}

