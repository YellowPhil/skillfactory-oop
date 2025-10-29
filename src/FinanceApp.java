import service.AuthService;
import service.FileService;
import service.ReportService;
import service.WalletService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;


public class FinanceApp {
    private AuthService authService;
    private WalletService walletService;
    private FileService fileService;
    private ReportService reportService;
    private Scanner scanner;
    private boolean running;
    
    public FinanceApp() {
        this.authService = new AuthService();
        this.walletService = new WalletService(authService);
        this.fileService = new FileService();
        this.reportService = new ReportService(authService, fileService);
        this.scanner = new Scanner(System.in);
        this.running = true;
    }
    
    public void start() {
        // Load data
        fileService.loadAll(authService);
        
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║     СИСТЕМА УПРАВЛЕНИЯ ЛИЧНЫМИ ФИНАНСАМИ               ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        
        // Main command loop
        while (running) {
            try {
                if (!authService.isLoggedIn()) {
                    showLoginMenu();
                } else {
                    showMainMenu();
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Save data on exit
        fileService.saveAll(authService.getAllUsers(), authService.getAllWallets());
        System.out.println("\nДанные сохранены. До свидания!");
        scanner.close();
    }
    
    private void showLoginMenu() {
        System.out.println("\n--- МЕНЮ ВХОДА ---");
        System.out.println("1. Войти");
        System.out.println("2. Зарегистрироваться");
        System.out.println("3. Выход");
        System.out.print("Выберите действие: ");
        
        String choice = scanner.nextLine().trim();
        
        switch (choice) {
            case "1":
                handleLogin();
                break;
            case "2":
                handleRegister();
                break;
            case "3":
                running = false;
                break;
            default:
                System.out.println("Неверный выбор");
        }
    }
    
    private void showMainMenu() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                    ГЛАВНОЕ МЕНЮ                         ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println("1.  Добавить доход");
        System.out.println("2.  Добавить расход");
        System.out.println("3.  Установить бюджет");
        System.out.println("4.  Просмотр статистики");
        System.out.println("5.  Просмотр истории транзакций");
        System.out.println("6.  Просмотр сводки по бюджетам");
        System.out.println("7.  Сохранить статистику в файл");
        System.out.println("8.  Рассчитать расходы по категориям");
        System.out.println("9.  Рассчитать доходы по категориям");
        System.out.println("10. Перевод средств другому пользователю");
        System.out.println("11. Выйти из аккаунта");
        System.out.println("12. Выход из приложения");
        System.out.print("Выберите действие: ");
        
        String choice = scanner.nextLine().trim();
        
        switch (choice) {
            case "1":
                handleAddIncome();
                break;
            case "2":
                handleAddExpense();
                break;
            case "3":
                handleSetBudget();
                break;
            case "4":
                reportService.displayStatistics();
                break;
            case "5":
                reportService.displayTransactionHistory();
                break;
            case "6":
                reportService.displayBudgetSummary();
                break;
            case "7":
                handleSaveStatistics();
                break;
            case "8":
                handleCalculateExpensesByCategories();
                break;
            case "9":
                handleCalculateIncomeByCategories();
                break;
            case "10":
                handleTransfer();
                break;
            case "11":
                authService.logout();
                break;
            case "12":
                running = false;
                break;
            default:
                System.out.println("Неверный выбор");
        }
    }
    
    private void handleLogin() {
        System.out.print("Логин: ");
        String login = scanner.nextLine().trim();
        System.out.print("Пароль: ");
        String password = scanner.nextLine().trim();
        
        authService.login(login, password);
    }
    
    private void handleRegister() {
        System.out.print("Логин: ");
        String login = scanner.nextLine().trim();
        System.out.print("Пароль: ");
        String password = scanner.nextLine().trim();
        System.out.print("Имя: ");
        String name = scanner.nextLine().trim();
        
        authService.register(login, password, name);
    }
    
    private void handleAddIncome() {
        System.out.print("Категория дохода: ");
        String category = scanner.nextLine().trim();
        System.out.print("Сумма: ");
        
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Описание (необязательно): ");
            String description = scanner.nextLine().trim();
            
            walletService.addIncome(category, amount, description.isEmpty() ? null : description);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Некорректная сумма");
        }
    }
    
    private void handleAddExpense() {
        System.out.print("Категория расхода: ");
        String category = scanner.nextLine().trim();
        System.out.print("Сумма: ");
        
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Описание (необязательно): ");
            String description = scanner.nextLine().trim();
            
            walletService.addExpense(category, amount, description.isEmpty() ? null : description);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Некорректная сумма");
        }
    }
    
    private void handleSetBudget() {
        System.out.print("Категория: ");
        String category = scanner.nextLine().trim();
        System.out.print("Лимит бюджета: ");
        
        try {
            double limit = Double.parseDouble(scanner.nextLine().trim());
            walletService.setBudget(category, limit);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Некорректная сумма");
        }
    }
    
    private void handleSaveStatistics() {
        System.out.print("Имя файла для сохранения (например, stats.txt): ");
        String filename = scanner.nextLine().trim();
        
        if (filename.isEmpty()) {
            filename = "statistics.txt";
        }
        
        reportService.displayAndSaveStatistics(filename);
    }
    
    private void handleCalculateExpensesByCategories() {
        System.out.print("Введите категории через запятую: ");
        String input = scanner.nextLine().trim();
        
        if (input.isEmpty()) {
            System.out.println("Ошибка: Не указаны категории");
            return;
        }
        
        List<String> categories = Arrays.asList(input.split(","));
        List<String> trimmedCategories = new ArrayList<>();
        for (String category : categories) {
            trimmedCategories.add(category.trim());
        }
        
        walletService.getExpensesForCategories(trimmedCategories);
    }
    
    private void handleCalculateIncomeByCategories() {
        System.out.print("Введите категории через запятую: ");
        String input = scanner.nextLine().trim();
        
        if (input.isEmpty()) {
            System.out.println("Ошибка: Не указаны категории");
            return;
        }
        
        List<String> categories = Arrays.asList(input.split(","));
        List<String> trimmedCategories = new ArrayList<>();
        for (String category : categories) {
            trimmedCategories.add(category.trim());
        }
        
        walletService.getIncomeForCategories(trimmedCategories);
    }
    
    private void handleTransfer() {
        System.out.print("Логин получателя: ");
        String recipientLogin = scanner.nextLine().trim();
        System.out.print("Сумма: ");
        
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Описание (необязательно): ");
            String description = scanner.nextLine().trim();
            
            walletService.transfer(recipientLogin, amount, description.isEmpty() ? null : description);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Некорректная сумма");
        }
    }
    
    public static void main(String[] args) {
        FinanceApp app = new FinanceApp();
        app.start();
    }
}

