package model;

import java.time.Year;

public class Book extends LibraryItem implements Borrowable {
    private String isbn;
    private String publisher;
    private int pages;
    private static final double LATE_FEE_PER_DAY = 0.50;
    
    public Book(String id, String title, String author, Year year, 
                String isbn, String publisher, int pages) {
        super(id, title, author, year);
        this.isbn = isbn;
        this.publisher = publisher;
        this.pages = pages;
    }
    
    @Override
    public String getItemType() {
        return "Book";
    }
    
    @Override
    public double getLateFeePerDay() {
        return LATE_FEE_PER_DAY;
    }
    
    @Override
    public boolean borrow(UserAccount user) {
        if (isAvailable()) {
            setAvailable(false);
            incrementBorrowCount();
            return true;
        }
        return false;
    }
    
    @Override
    public boolean returnItem(UserAccount user) {
        setAvailable(true);
        return true;
    }
    
    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate * LATE_FEE_PER_DAY;
    }
    
    // Getters
    public String getIsbn() { return isbn; }
    public String getPublisher() { return publisher; }
    public int getPages() { return pages; }
}