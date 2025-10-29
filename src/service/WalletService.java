package service;

import model.Budget;
import model.Transaction;
import model.TransactionType;
import model.Wallet;

import java.util.List;
import java.util.Map;

/**
 * Service for wallet operations
 */
public class WalletService {
    private AuthService authService;
    
    public WalletService(AuthService authService) {
        this.authService = authService;
    }
    
    /**
     * Add income to current user's wallet
     */
    public boolean addIncome(String category, double amount, String description) {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return false;
        }
        
        if (!validateAmount(amount)) {
            return false;
        }
        
        if (!validateCategory(category)) {
            return false;
        }
        
        Wallet wallet = authService.getCurrentWallet();
        Transaction transaction = new Transaction(category, amount, TransactionType.INCOME, description);
        wallet.addTransaction(transaction);
        System.out.println("Доход добавлен: " + category + " - " + String.format("%.2f", amount));
        return true;
    }
    
    /**
     * Add expense to current user's wallet
     */
    public boolean addExpense(String category, double amount, String description) {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return false;
        }
        
        if (!validateAmount(amount)) {
            return false;
        }
        
        if (!validateCategory(category)) {
            return false;
        }
        
        Wallet wallet = authService.getCurrentWallet();
        Transaction transaction = new Transaction(category, amount, TransactionType.EXPENSE, description);
        wallet.addTransaction(transaction);
        
        // Check budget
        Budget budget = wallet.getBudget(category);
        if (budget != null) {
            double spent = wallet.getExpensesByCategory(category);
            if (spent > budget.getLimit()) {
                System.out.println("⚠️ ВНИМАНИЕ: Превышен бюджет по категории '" + category + "'!");
                System.out.println("   Лимит: " + String.format("%.2f", budget.getLimit()) + 
                                 ", Потрачено: " + String.format("%.2f", spent));
            }
        }
        
        // Check if expenses exceed income
        if (wallet.getTotalExpenses() > wallet.getTotalIncome()) {
            System.out.println("⚠️ ВНИМАНИЕ: Ваши расходы превысили доходы!");
            System.out.println("   Доходы: " + String.format("%.2f", wallet.getTotalIncome()) + 
                             ", Расходы: " + String.format("%.2f", wallet.getTotalExpenses()));
        }
        
        System.out.println("Расход добавлен: " + category + " - " + String.format("%.2f", amount));
        return true;
    }
    
    /**
     * Set budget for a category
     */
    public boolean setBudget(String category, double limit) {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return false;
        }
        
        if (!validateAmount(limit)) {
            return false;
        }
        
        if (!validateCategory(category)) {
            return false;
        }
        
        Wallet wallet = authService.getCurrentWallet();
        wallet.setBudget(category, limit);
        System.out.println("Бюджет установлен для категории '" + category + "': " + String.format("%.2f", limit));
        return true;
    }
    
    /**
     * Transfer money to another user
     */
    public boolean transfer(String recipientLogin, double amount, String description) {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return false;
        }
        
        if (!validateAmount(amount)) {
            return false;
        }
        
        if (!authService.userExists(recipientLogin)) {
            System.out.println("Ошибка: Получатель с логином '" + recipientLogin + "' не найден");
            return false;
        }
        
        if (authService.getCurrentUser().getLogin().equals(recipientLogin)) {
            System.out.println("Ошибка: Нельзя переводить средства самому себе");
            return false;
        }
        
        Wallet senderWallet = authService.getCurrentWallet();
        Wallet recipientWallet = authService.getWallet(recipientLogin);
        
        if (recipientWallet == null) {
            System.out.println("Ошибка: Кошелёк получателя не найден");
            return false;
        }
        
        // Check if sender has enough balance
        if (senderWallet.getBalance() < amount) {
            System.out.println("Ошибка: Недостаточно средств для перевода");
            System.out.println("   Баланс: " + String.format("%.2f", senderWallet.getBalance()) + 
                             ", Требуется: " + String.format("%.2f", amount));
            return false;
        }
        
        // Create transfer transactions
        String transferDesc = description != null ? description : "Перевод";
        Transaction outgoing = new Transaction("Перевод", amount, TransactionType.TRANSFER_OUT, 
                                              transferDesc + " (кому: " + recipientLogin + ")");
        Transaction incoming = new Transaction("Перевод", amount, TransactionType.TRANSFER_IN, 
                                              transferDesc + " (от: " + authService.getCurrentUser().getLogin() + ")");
        
        senderWallet.addTransaction(outgoing);
        recipientWallet.addTransaction(incoming);
        
        System.out.println("Перевод выполнен успешно!");
        System.out.println("   Отправлено: " + String.format("%.2f", amount) + " -> " + recipientLogin);
        System.out.println("   Новый баланс: " + String.format("%.2f", senderWallet.getBalance()));
        
        return true;
    }
    
    /**
     * Get expenses for specific categories
     */
    public double getExpensesForCategories(List<String> categories) {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return 0;
        }
        
        Wallet wallet = authService.getCurrentWallet();
        Map<String, Double> expenses = wallet.getExpensesByCategory();
        
        double total = 0;
        boolean hasErrors = false;
        
        for (String category : categories) {
            if (expenses.containsKey(category)) {
                total += expenses.get(category);
            } else {
                System.out.println("⚠️ Категория '" + category + "' не найдена в расходах");
                hasErrors = true;
            }
        }
        
        if (!hasErrors) {
            System.out.println("Общие расходы по выбранным категориям: " + String.format("%.2f", total));
        }
        
        return total;
    }
    
    /**
     * Get income for specific categories
     */
    public double getIncomeForCategories(List<String> categories) {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return 0;
        }
        
        Wallet wallet = authService.getCurrentWallet();
        Map<String, Double> income = wallet.getIncomeByCategory();
        
        double total = 0;
        boolean hasErrors = false;
        
        for (String category : categories) {
            if (income.containsKey(category)) {
                total += income.get(category);
            } else {
                System.out.println("⚠️ Категория '" + category + "' не найдена в доходах");
                hasErrors = true;
            }
        }
        
        if (!hasErrors) {
            System.out.println("Общие доходы по выбранным категориям: " + String.format("%.2f", total));
        }
        
        return total;
    }
    
    private boolean validateAmount(double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: Сумма должна быть больше нуля");
            return false;
        }
        return true;
    }
    
    private boolean validateCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            System.out.println("Ошибка: Категория не может быть пустой");
            return false;
        }
        return true;
    }
}

