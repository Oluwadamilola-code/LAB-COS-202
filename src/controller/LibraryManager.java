package controller;

import model.UserAccount;
import model.LibraryItem;
import model.*;
import util.FileHandler;
import util.IDGenerator;

import java.time.Year;
import java.util.*;
import java.util.stream.Collectors;

public class LibraryManager {
    private LibraryDatabase database;
    private FileHandler fileHandler;
    
    public LibraryManager() {
        this.database = new LibraryDatabase();
        this.fileHandler = new FileHandler();
        loadData();
    }
    
    // Item operations
    public void addBook(String title, String author, int year, String isbn, String publisher, int pages) {
        String id = IDGenerator.generateItemId();
        Book book = new Book(id, title, author, Year.of(year), isbn, publisher, pages);
        database.addItem(book);
        saveData();
    }
    
    public void addMagazine(String title, String author, int year, int issueNumber, String frequency) {
        String id = IDGenerator.generateItemId();
        Magazine magazine = new Magazine(id, title, author, Year.of(year), issueNumber, frequency);
        database.addItem(magazine);
        saveData();
    }
    
    public void addJournal(String title, String author, int year, String field, int volume) {
        String id = IDGenerator.generateItemId();
        Journal journal = new Journal(id, title, author, Year.of(year), field, volume);
        database.addItem(journal);
        saveData();
    }
    
    public void removeItem(LibraryItem item) {
        database.removeItem(item);
        saveData();
    }
    
    public boolean undo() {
        boolean result = database.undo();
        if (result) saveData();
        return result;
    }
    
    // Borrow/Return operations
    public boolean borrowItem(String itemId, String userId) {
        LibraryItem item = findItemById(itemId);
        UserAccount user = database.findUser(userId);
        
        if (item == null || user == null) return false;
        
        if (item.isAvailable()) {
            if (item instanceof Borrowable) {
                boolean borrowed = ((Borrowable) item).borrow(user);
                if (borrowed) {
                    user.borrowItem(item);
                    database.updateCache(item);
                    saveData();
                    return true;
                }
            }
        } else {
            // Add to waitlist
            database.addToWaitlist(item, user);
        }
        return false;
    }
    
    public boolean returnItem(String itemId, String userId) {
        LibraryItem item = findItemById(itemId);
        UserAccount user = database.findUser(userId);
        
        if (item == null || user == null) return false;
        
        if (item instanceof Borrowable) {
            boolean returned = ((Borrowable) item).returnItem(user);
            if (returned) {
                user.returnItem(item);
                
                // Check waitlist
                UserAccount nextUser = database.getNextInWaitlist(item);
                if (nextUser != null) {
                    // Notify next user (in real system, send email)
                    System.out.println("Notifying " + nextUser.getName() + " that item is available");
                }
                saveData();
                return true;
            }
        }
        return false;
    }
    
    // User operations
    public void addUser(String name, String email, String phone) {
        String id = IDGenerator.generateUserId();
        UserAccount user = new UserAccount(id, name, email, phone);
        database.addUser(user);
        saveData();
    }
    
    // Search operations
    public LibraryItem findItemById(String id) {
        return database.getAllItems().stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
    
    public List<LibraryItem> searchItems(String query, String searchType) {
        List<LibraryItem> results = new ArrayList<>();
        
        // Using linear search
        for (LibraryItem item : database.getAllItems()) {
            boolean matches = false;
            switch (searchType.toLowerCase()) {
                case "title":
                    matches = item.getTitle().toLowerCase().contains(query.toLowerCase());
                    break;
                case "author":
                    matches = item.getAuthor().toLowerCase().contains(query.toLowerCase());
                    break;
                case "type":
                    matches = item.getItemType().toLowerCase().contains(query.toLowerCase());
                    break;
            }
            if (matches) {
                results.add(item);
            }
        }
        return results;
    }
    
    // Recursive search
    public List<LibraryItem> recursiveSearch(String query, String field) {
        List<LibraryItem> items = database.getAllItems();
        List<LibraryItem> results = new ArrayList<>();
        recursiveSearchHelper(items, query, field, 0, results);
        return results;
    }
    
    private void recursiveSearchHelper(List<LibraryItem> items, String query, 
                                      String field, int index, List<LibraryItem> results) {
        if (index >= items.size()) return;
        
        LibraryItem item = items.get(index);
        boolean matches = false;
        
        switch (field.toLowerCase()) {
            case "title":
                matches = item.getTitle().toLowerCase().contains(query.toLowerCase());
                break;
            case "author":
                matches = item.getAuthor().toLowerCase().contains(query.toLowerCase());
                break;
        }
        
        if (matches) {
            results.add(item);
        }
        
        recursiveSearchHelper(items, query, field, index + 1, results);
    }
    
    // Sorting operations
    public List<LibraryItem> sortItems(String criteria, String algorithm) {
        List<LibraryItem> items = new ArrayList<>(database.getAllItems());
        
        switch (algorithm) {
            case "Selection Sort":
                selectionSort(items, criteria);
                break;
            case "Insertion Sort":
                insertionSort(items, criteria);
                break;
            case "Merge Sort":
                items = mergeSort(items, criteria);
                break;
            case "Quick Sort":
                quickSort(items, 0, items.size() - 1, criteria);
                break;
        }
        return items;
    }
    
    private void selectionSort(List<LibraryItem> items, String criteria) {
        int n = items.size();
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (compare(items.get(j), items.get(minIdx), criteria) < 0) {
                    minIdx = j;
                }
            }
            Collections.swap(items, i, minIdx);
        }
    }
    
    private void insertionSort(List<LibraryItem> items, String criteria) {
        int n = items.size();
        for (int i = 1; i < n; i++) {
            LibraryItem key = items.get(i);
            int j = i - 1;
            while (j >= 0 && compare(items.get(j), key, criteria) > 0) {
                items.set(j + 1, items.get(j));
                j--;
            }
            items.set(j + 1, key);
        }
    }
    
    private List<LibraryItem> mergeSort(List<LibraryItem> items, String criteria) {
        if (items.size() <= 1) return items;
        
        int mid = items.size() / 2;
        List<LibraryItem> left = new ArrayList<>(items.subList(0, mid));
        List<LibraryItem> right = new ArrayList<>(items.subList(mid, items.size()));
        
        left = mergeSort(left, criteria);
        right = mergeSort(right, criteria);
        
        return merge(left, right, criteria);
    }
    
    private List<LibraryItem> merge(List<LibraryItem> left, List<LibraryItem> right, String criteria) {
        List<LibraryItem> result = new ArrayList<>();
        int i = 0, j = 0;
        
        while (i < left.size() && j < right.size()) {
            if (compare(left.get(i), right.get(j), criteria) <= 0) {
                result.add(left.get(i));
                i++;
            } else {
                result.add(right.get(j));
                j++;
            }
        }
        
        result.addAll(left.subList(i, left.size()));
        result.addAll(right.subList(j, right.size()));
        
        return result;
    }
    
    private void quickSort(List<LibraryItem> items, int low, int high, String criteria) {
        if (low < high) {
            int pi = partition(items, low, high, criteria);
            quickSort(items, low, pi - 1, criteria);
            quickSort(items, pi + 1, high, criteria);
        }
    }
    
    private int partition(List<LibraryItem> items, int low, int high, String criteria) {
        LibraryItem pivot = items.get(high);
        int i = low - 1;
        
        for (int j = low; j < high; j++) {
            if (compare(items.get(j), pivot, criteria) <= 0) {
                i++;
                Collections.swap(items, i, j);
            }
        }
        
        Collections.swap(items, i + 1, high);
        return i + 1;
    }
    
    private int compare(LibraryItem a, LibraryItem b, String criteria) {
        switch (criteria) {
            case "title":
                return a.getTitle().compareToIgnoreCase(b.getTitle());
            case "author":
                return a.getAuthor().compareToIgnoreCase(b.getAuthor());
            case "year":
                return a.getYear().compareTo(b.getYear());
            default:
                return 0;
        }
    }
    
    // Report generation
    public List<LibraryItem> getMostBorrowedItems(int limit) {
        return database.getAllItems().stream()
                .sorted((a, b) -> Integer.compare(b.getBorrowCount(), a.getBorrowCount()))
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    public List<UserAccount> getUsersWithOverdueItems() {
        List<UserAccount> overdueUsers = new ArrayList<>();
        for (UserAccount user : database.getAllUsers()) {
            for (LibraryItem item : user.getCurrentlyBorrowed()) {
                // Check if item is overdue (simplified - would need proper tracking)
                if (user.getBorrowingHistory().stream()
                        .anyMatch(record -> record.getItem().equals(item) && record.isOverdue())) {
                    overdueUsers.add(user);
                    break;
                }
            }
        }
        return overdueUsers;
    }
    
    public Map<String, Long> getCategoryDistribution() {
        return database.getAllItems().stream()
                .collect(Collectors.groupingBy(
                    LibraryItem::getItemType,
                    Collectors.counting()
                ));
    }
    
    // Recursive count by category
    public int recursiveCountByCategory(String category) {
        return recursiveCountHelper(database.getAllItems(), category, 0);
    }
    
    private int recursiveCountHelper(List<LibraryItem> items, String category, int index) {
        if (index >= items.size()) return 0;
        
        int count = items.get(index).getItemType().equalsIgnoreCase(category) ? 1 : 0;
        return count + recursiveCountHelper(items, category, index + 1);
    }
    
    // Recursive overdue fee calculation
    public double calculateTotalOverdueFees() {
        return recursiveOverdueFee(database.getAllUsers(), 0);
    }
    
    private double recursiveOverdueFee(List<UserAccount> users, int index) {
        if (index >= users.size()) return 0.0;
        
        double userFees = 0.0;
        for (BorrowController record : users.get(index).getBorrowingHistory()) {
            if (record.isOverdue()) {
                userFees += record.calculateDaysLate() * record.getItem().getLateFeePerDay();
            }
        }
        
        return userFees + recursiveOverdueFee(users, index + 1);
    }
    
    // Data persistence
    public void saveData() {
        fileHandler.saveDatabase(database);
    }
    
    public void loadData() {
        LibraryDatabase loaded = fileHandler.loadDatabase();
        if (loaded != null) {
            this.database = loaded;
        }
    }
    
    // Getters
    public LibraryDatabase getDatabase() { return database; }
}