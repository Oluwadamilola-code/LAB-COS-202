package model;

import java.io.Serializable;
import java.time.Year;

public abstract class LibraryItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    protected String id;
    protected String title;
    protected String author;
    protected Year year;
    protected boolean isAvailable;
    protected int borrowCount;
    
    public LibraryItem(String id, String title, String author, Year year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
        this.isAvailable = true;
        this.borrowCount = 0;
    }
    
    // Abstract methods
    public abstract String getItemType();
    public abstract double getLateFeePerDay();
    
    // Getters and Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Year getYear() { return year; }
    public boolean isAvailable() { return isAvailable; }
    public int getBorrowCount() { return borrowCount; }
    
    public void setAvailable(boolean available) { isAvailable = available; }
    public void incrementBorrowCount() { borrowCount++; }
    
    @Override
    public String toString() {
        return String.format("%s - %s by %s (%d)", id, title, author, year.getValue());
    }
}