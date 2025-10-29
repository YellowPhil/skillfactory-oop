package service;

import model.User;
import model.Wallet;

import java.util.HashMap;
import java.util.Map;

/**
 * Service for user authentication and registration
 */
public class AuthService {
    private Map<String, User> users;
    private Map<String, Wallet> wallets;
    private User currentUser;
    
    public AuthService() {
        this.users = new HashMap<>();
        this.wallets = new HashMap<>();
        this.currentUser = null;
    }
    
    /**
     * Register a new user
     */
    public boolean register(String login, String password, String name) {
        if (login == null || login.trim().isEmpty()) {
            System.out.println("Ошибка: Логин не может быть пустым");
            return false;
        }
        
        if (password == null || password.trim().isEmpty()) {
            System.out.println("Ошибка: Пароль не может быть пустым");
            return false;
        }
        
        if (users.containsKey(login)) {
            System.out.println("Ошибка: Пользователь с таким логином уже существует");
            return false;
        }
        
        User user = new User(login, password, name);
        users.put(login, user);
        wallets.put(login, new Wallet(login));
        System.out.println("Пользователь успешно зарегистрирован: " + login);
        return true;
    }
    
    /**
     * Login a user
     */
    public boolean login(String login, String password) {
        if (login == null || password == null) {
            System.out.println("Ошибка: Логин и пароль не могут быть пустыми");
            return false;
        }
        
        User user = users.get(login);
        if (user == null) {
            System.out.println("Ошибка: Пользователь не найден");
            return false;
        }
        
        if (!user.getPassword().equals(password)) {
            System.out.println("Ошибка: Неверный пароль");
            return false;
        }
        
        currentUser = user;
        System.out.println("Добро пожаловать, " + user.getName() + "!");
        return true;
    }
    
    /**
     * Logout current user
     */
    public void logout() {
        if (currentUser != null) {
            System.out.println("До свидания, " + currentUser.getName() + "!");
            currentUser = null;
        }
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Get current user
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Get wallet for current user
     */
    public Wallet getCurrentWallet() {
        if (currentUser == null) {
            return null;
        }
        return wallets.get(currentUser.getLogin());
    }
    
    /**
     * Get wallet by user login
     */
    public Wallet getWallet(String login) {
        return wallets.get(login);
    }
    
    /**
     * Set wallet for a user (used when loading from file)
     */
    public void setWallet(String login, Wallet wallet) {
        wallets.put(login, wallet);
    }
    
    /**
     * Check if user exists
     */
    public boolean userExists(String login) {
        return users.containsKey(login);
    }
    
    /**
     * Get all wallets
     */
    public Map<String, Wallet> getAllWallets() {
        return wallets;
    }
    
    /**
     * Get all users
     */
    public Map<String, User> getAllUsers() {
        return users;
    }
}

