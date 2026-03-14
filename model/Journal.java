package model;

import java.time.Year;

public class Journal extends LibraryItem implements Borrowable {
    private String field;
    private int volume;
    private static final double LATE_FEE_PER_DAY = 0.75;
    
    public Journal(String id, String title, String author, Year year,
                   String field, int volume) {
        super(id, title, author, year);
        this.field = field;
        this.volume = volume;
    }
    
    @Override
    public String getItemType() {
        return "Journal";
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
    public String getField() { return field; }
    public int getVolume() { return volume; }
}