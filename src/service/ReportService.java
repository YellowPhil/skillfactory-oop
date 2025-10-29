package service;

import model.Budget;
import model.Transaction;
import model.Wallet;

import java.util.Map;

/**
 * Service for generating financial reports and statistics
 */
public class ReportService {
    private AuthService authService;
    private FileService fileService;
    
    public ReportService(AuthService authService, FileService fileService) {
        this.authService = authService;
        this.fileService = fileService;
    }
    
    /**
     * Display complete financial statistics
     */
    public void displayStatistics() {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return;
        }
        
        String report = generateStatisticsReport();
        System.out.println(report);
    }
    
    /**
     * Display statistics and save to file
     */
    public void displayAndSaveStatistics(String filename) {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return;
        }
        
        String report = generateStatisticsReport();
        System.out.println(report);
        fileService.exportStatistics(filename, report);
    }
    
    /**
     * Generate statistics report
     */
    private String generateStatisticsReport() {
        Wallet wallet = authService.getCurrentWallet();
        StringBuilder sb = new StringBuilder();
        
        sb.append("\n");
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("              ФИНАНСОВАЯ СТАТИСТИКА\n");
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("\n");
        
        // Balance
        sb.append(String.format("💰 Текущий баланс: %.2f\n", wallet.getBalance()));
        sb.append("\n");
        
        // Total Income
        sb.append(String.format("📈 Общий доход: %.2f\n", wallet.getTotalIncome()));
        
        // Income by categories
        Map<String, Double> incomeByCategory = wallet.getIncomeByCategory();
        if (!incomeByCategory.isEmpty()) {
            sb.append("   Доходы по категориям:\n");
            for (Map.Entry<String, Double> entry : incomeByCategory.entrySet()) {
                sb.append(String.format("   • %s: %.2f\n", entry.getKey(), entry.getValue()));
            }
        }
        sb.append("\n");
        
        // Total Expenses
        sb.append(String.format("📉 Общие расходы: %.2f\n", wallet.getTotalExpenses()));
        
        // Expenses by categories
        Map<String, Double> expensesByCategory = wallet.getExpensesByCategory();
        if (!expensesByCategory.isEmpty()) {
            sb.append("   Расходы по категориям:\n");
            for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
                sb.append(String.format("   • %s: %.2f\n", entry.getKey(), entry.getValue()));
            }
        }
        sb.append("\n");
        
        // Budgets
        Map<String, Budget> budgets = wallet.getBudgets();
        if (!budgets.isEmpty()) {
            sb.append("💼 Бюджет по категориям:\n");
            for (Budget budget : budgets.values()) {
                double spent = wallet.getExpensesByCategory(budget.getCategory());
                double remaining = budget.getLimit() - spent;
                String status = remaining >= 0 ? "✓" : "⚠";
                
                sb.append(String.format("   %s %s: %.2f, Потрачено: %.2f, Остаток: %.2f\n", 
                    status,
                    budget.getCategory(), 
                    budget.getLimit(), 
                    spent,
                    remaining));
            }
        } else {
            sb.append("💼 Бюджеты не установлены\n");
        }
        sb.append("\n");
        
        sb.append("═══════════════════════════════════════════════════════════\n");
        
        return sb.toString();
    }
    
    /**
     * Display transaction history
     */
    public void displayTransactionHistory() {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return;
        }
        
        Wallet wallet = authService.getCurrentWallet();
        
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("              ИСТОРИЯ ТРАНЗАКЦИЙ");
        System.out.println("═══════════════════════════════════════════════════════════\n");
        
        if (wallet.getTransactions().isEmpty()) {
            System.out.println("Нет транзакций");
        } else {
            for (Transaction transaction : wallet.getTransactions()) {
                System.out.println(transaction);
            }
        }
        
        System.out.println("\n═══════════════════════════════════════════════════════════\n");
    }
    
    /**
     * Display budget summary
     */
    public void displayBudgetSummary() {
        if (!authService.isLoggedIn()) {
            System.out.println("Ошибка: Необходимо авторизоваться");
            return;
        }
        
        Wallet wallet = authService.getCurrentWallet();
        Map<String, Budget> budgets = wallet.getBudgets();
        
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("              СВОДКА ПО БЮДЖЕТАМ");
        System.out.println("═══════════════════════════════════════════════════════════\n");
        
        if (budgets.isEmpty()) {
            System.out.println("Бюджеты не установлены");
        } else {
            for (Budget budget : budgets.values()) {
                double spent = wallet.getExpensesByCategory(budget.getCategory());
                double remaining = budget.getLimit() - spent;
                double percentage = (spent / budget.getLimit()) * 100;
                
                System.out.println("Категория: " + budget.getCategory());
                System.out.println("   Лимит: " + String.format("%.2f", budget.getLimit()));
                System.out.println("   Потрачено: " + String.format("%.2f", spent) + 
                                 " (" + String.format("%.1f%%", percentage) + ")");
                System.out.println("   Остаток: " + String.format("%.2f", remaining));
                
                if (remaining < 0) {
                    System.out.println("   ⚠️ ПРЕВЫШЕНИЕ БЮДЖЕТА!");
                } else if (percentage >= 80) {
                    System.out.println("   ⚠️ Использовано более 80% бюджета");
                }
                System.out.println();
            }
        }
        
        System.out.println("═══════════════════════════════════════════════════════════\n");
    }
}

