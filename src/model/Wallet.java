package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a user's wallet containing transactions and budgets
 */
public class Wallet implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String ownerLogin;
    private List<Transaction> transactions;
    private Map<String, Budget> budgets;
    
    public Wallet(String ownerLogin) {
        this.ownerLogin = ownerLogin;
        this.transactions = new ArrayList<>();
        this.budgets = new HashMap<>();
    }
    
    public String getOwnerLogin() {
        return ownerLogin;
    }
    
    public List<Transaction> getTransactions() {
        return transactions;
    }
    
    public Map<String, Budget> getBudgets() {
        return budgets;
    }
    
    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
    
    public void setBudget(String category, double limit) {
        budgets.put(category, new Budget(category, limit));
    }
    
    public Budget getBudget(String category) {
        return budgets.get(category);
    }
    
    public double getBalance() {
        return getTotalIncome() - getTotalExpenses();
    }
    
    public double getTotalIncome() {
        return transactions.stream()
            .filter(t -> t.getType() == TransactionType.INCOME || t.getType() == TransactionType.TRANSFER_IN)
            .mapToDouble(Transaction::getAmount)
            .sum();
    }
    
    public double getTotalExpenses() {
        return transactions.stream()
            .filter(t -> t.getType() == TransactionType.EXPENSE || t.getType() == TransactionType.TRANSFER_OUT)
            .mapToDouble(Transaction::getAmount)
            .sum();
    }
    
    public Map<String, Double> getIncomeByCategory() {
        Map<String, Double> incomeByCategory = new HashMap<>();
        transactions.stream()
            .filter(t -> t.getType() == TransactionType.INCOME || t.getType() == TransactionType.TRANSFER_IN)
            .forEach(t -> incomeByCategory.merge(t.getCategory(), t.getAmount(), Double::sum));
        return incomeByCategory;
    }
    
    public Map<String, Double> getExpensesByCategory() {
        Map<String, Double> expensesByCategory = new HashMap<>();
        transactions.stream()
            .filter(t -> t.getType() == TransactionType.EXPENSE || t.getType() == TransactionType.TRANSFER_OUT)
            .forEach(t -> expensesByCategory.merge(t.getCategory(), t.getAmount(), Double::sum));
        return expensesByCategory;
    }
    
    public double getExpensesByCategory(String category) {
        return transactions.stream()
            .filter(t -> (t.getType() == TransactionType.EXPENSE || t.getType() == TransactionType.TRANSFER_OUT) 
                      && t.getCategory().equalsIgnoreCase(category))
            .mapToDouble(Transaction::getAmount)
            .sum();
    }
    
    public double getIncomeByCategory(String category) {
        return transactions.stream()
            .filter(t -> (t.getType() == TransactionType.INCOME || t.getType() == TransactionType.TRANSFER_IN) 
                      && t.getCategory().equalsIgnoreCase(category))
            .mapToDouble(Transaction::getAmount)
            .sum();
    }
}

