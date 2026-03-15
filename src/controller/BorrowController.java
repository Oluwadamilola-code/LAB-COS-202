package controller;

import model.LibraryItem;
import model.UserAccount;
import java.io.Serializable;
import java.time.LocalDate;

public class BorrowController implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private LibraryItem item;
    private UserAccount user;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double lateFee;
    
    public BorrowController(LibraryItem item, UserAccount user) {
        this.item = item;
        this.user = user;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(14); // 14 days borrowing period
        this.returnDate = null;
        this.lateFee = 0.0;
    }
    
    public boolean isOverdue() {
        if (returnDate != null) return false;
        return LocalDate.now().isAfter(dueDate);
    }
    
    public int calculateDaysLate() {
        if (!isOverdue()) return 0;
        LocalDate now = LocalDate.now();
        return (int) (now.toEpochDay() - dueDate.toEpochDay());
    }
    
    // Getters and Setters
    public LibraryItem getItem() { return item; }
    public UserAccount getUser() { return user; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getLateFee() { return lateFee; }
    
    public void setReturnDate(LocalDate returnDate) { 
        this.returnDate = returnDate;
        if (returnDate != null && returnDate.isAfter(dueDate)) {
            int daysLate = (int) (returnDate.toEpochDay() - dueDate.toEpochDay());
            this.lateFee = daysLate * item.getLateFeePerDay();
        }
    }
}