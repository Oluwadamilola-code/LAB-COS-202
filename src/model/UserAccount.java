package model;

import controller.BorrowController;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserAccount implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String userId;
    private String name;
    private String email;
    private String phone;
    private List<BorrowController> borrowingHistory;
    private List<LibraryItem> currentlyBorrowed;
    
    public UserAccount(String userId, String name, String email, String phone) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowingHistory = new ArrayList<>();
        this.currentlyBorrowed = new ArrayList<>();
    }
    
    public void borrowItem(LibraryItem item) {
        currentlyBorrowed.add(item);
        borrowingHistory.add(new BorrowController(item, this));
    }
    
    public void returnItem(LibraryItem item) {
        currentlyBorrowed.remove(item);
        // Update the borrowing record
        for (BorrowController record : borrowingHistory) {
            if (record.getItem().equals(item) && record.getReturnDate() == null) {
                record.setReturnDate(java.time.LocalDate.now());
                break;
            }
        }
    }
    
    // Getters and Setters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<BorrowController> getBorrowingHistory() { return borrowingHistory; }
    public List<LibraryItem> getCurrentlyBorrowed() { return currentlyBorrowed; }
    
    @Override
    public String toString() {
        return String.format("%s - %s (%s)", userId, name, email);
    }
}