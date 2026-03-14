package model;

import java.time.Year;

public class Magazine extends LibraryItem implements Borrowable {
    private int issueNumber;
    private String frequency;
    private static final double LATE_FEE_PER_DAY = 0.25;
    
    public Magazine(String id, String title, String author, Year year,
                    int issueNumber, String frequency) {
        super(id, title, author, year);
        this.issueNumber = issueNumber;
        this.frequency = frequency;
    }
    
    @Override
    public String getItemType() {
        return "Magazine";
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
    public int getIssueNumber() { return issueNumber; }
    public String getFrequency() { return frequency; }
}