package controller;

import java.io.Serializable;
import java.util.*;

import model.UserAccount;
import model.LibraryItem;

public class LibraryDatabase implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private List<LibraryItem> items;
    private List<UserAccount> users;
    private Map<String, Queue<UserAccount>> waitlists;
    private Stack<Runnable> undoStack;
    private LibraryItem[] cache;
    private int cacheSize;
    
    public LibraryDatabase() {
        this.items = new ArrayList<>();
        this.users = new ArrayList<>();
        this.waitlists = new HashMap<>();
        this.undoStack = new Stack<>();
        this.cache = new LibraryItem[10]; // Fixed size cache for most frequent items
        this.cacheSize = 0;
    }
    
    // Item management
    public void addItem(LibraryItem item) {
        items.add(item);
        undoStack.push(() -> items.remove(item));
    }
    
    public void removeItem(LibraryItem item) {
        if (items.remove(item)) {
            undoStack.push(() -> items.add(item));
        }
    }
    
    public List<LibraryItem> getAllItems() {
        return new ArrayList<>(items);
    }
    
    // User management
    public void addUser(UserAccount user) {
        users.add(user);
    }
    
    public UserAccount findUser(String userId) {
        return users.stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst()
                .orElse(null);
    }
    
    public List<UserAccount> getAllUsers() {
        return new ArrayList<>(users);
    }
    
    // Waitlist management
    public void addToWaitlist(LibraryItem item, UserAccount user) {
        waitlists.computeIfAbsent(item.getId(), k -> new LinkedList<>()).add(user);
    }
    
    public UserAccount getNextInWaitlist(LibraryItem item) {
        Queue<UserAccount> queue = waitlists.get(item.getId());
        return queue != null ? queue.poll() : null;
    }
    
    // Undo functionality
    public boolean undo() {
        if (!undoStack.isEmpty()) {
            undoStack.pop().run();
            return true;
        }
        return false;
    }
    
    // Cache management
    public void updateCache(LibraryItem item) {
        // Simple FIFO cache
        if (cacheSize < cache.length) {
            cache[cacheSize++] = item;
        } else {
            // Shift elements left
            System.arraycopy(cache, 1, cache, 0, cache.length - 1);
            cache[cache.length - 1] = item;
        }
    }
    
    public LibraryItem[] getCache() {
        return cache;
    }
}