package service;

import model.User;
import model.Wallet;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Service for saving and loading wallet data
 */
public class FileService {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.dat";
    private static final String WALLETS_FILE = DATA_DIR + "/wallets.dat";
    
    /**
     * Save all users and wallets to files
     */
    public void saveAll(Map<String, User> users, Map<String, Wallet> wallets) {
        createDataDirectory();
        saveUsers(users);
        saveWallets(wallets);
    }
    
    /**
     * Load all users and wallets from files
     */
    public void loadAll(AuthService authService) {
        Map<String, User> users = loadUsers();
        Map<String, Wallet> wallets = loadWallets();
        
        if (users != null) {
            for (Map.Entry<String, User> entry : users.entrySet()) {
                authService.getAllUsers().put(entry.getKey(), entry.getValue());
            }
        }
        
        if (wallets != null) {
            for (Map.Entry<String, Wallet> entry : wallets.entrySet()) {
                authService.setWallet(entry.getKey(), entry.getValue());
            }
        }
        
        if (users != null && users.size() > 0) {
            System.out.println("Загружено пользователей: " + users.size());
        }
    }
    
    /**
     * Save wallet data for a specific user
     */
    public void saveWallet(String login, Wallet wallet) {
        createDataDirectory();
        String filename = DATA_DIR + "/" + login + "_wallet.dat";
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(wallet);
            System.out.println("Кошелёк сохранён в файл: " + filename);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении кошелька: " + e.getMessage());
        }
    }
    
    /**
     * Load wallet data for a specific user
     */
    public Wallet loadWallet(String login) {
        String filename = DATA_DIR + "/" + login + "_wallet.dat";
        File file = new File(filename);
        
        if (!file.exists()) {
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            Wallet wallet = (Wallet) ois.readObject();
            System.out.println("Кошелёк загружен из файла: " + filename);
            return wallet;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке кошелька: " + e.getMessage());
            return null;
        }
    }
    
    private void saveUsers(Map<String, User> users) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении пользователей: " + e.getMessage());
        }
    }
    
    private void saveWallets(Map<String, Wallet> wallets) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(WALLETS_FILE))) {
            oos.writeObject(wallets);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении кошельков: " + e.getMessage());
        }
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, User> loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USERS_FILE))) {
            return (Map<String, User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке пользователей: " + e.getMessage());
            return new HashMap<>();
        }
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, Wallet> loadWallets() {
        File file = new File(WALLETS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(WALLETS_FILE))) {
            return (Map<String, Wallet>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка при загрузке кошельков: " + e.getMessage());
            return new HashMap<>();
        }
    }
    
    private void createDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdir();
        }
    }
    
    /**
     * Export statistics to a text file
     */
    public void exportStatistics(String filename, String content) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println(content);
            System.out.println("Статистика сохранена в файл: " + filename);
        } catch (IOException e) {
            System.out.println("Ошибка при сохранении статистики: " + e.getMessage());
        }
    }
}

