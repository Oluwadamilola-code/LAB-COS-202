package controller;

import model.LibraryItem;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

public class SearchEngine {
    
    // Binary search (requires sorted list)
    public LibraryItem binarySearchByTitle(List<LibraryItem> items, String title) {
        // First sort by title
        List<LibraryItem> sortedItems = new ArrayList<>(items);
        sortedItems.sort(Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER));
        
        return binarySearchHelper(sortedItems, title, 0, sortedItems.size() - 1);
    }
    
    private LibraryItem binarySearchHelper(List<LibraryItem> items, String title, 
                                          int left, int right) {
        if (left > right) return null;
        
        int mid = left + (right - left) / 2;
        String midTitle = items.get(mid).getTitle();
        
        int comparison = midTitle.compareToIgnoreCase(title);
        
        if (comparison == 0) {
            return items.get(mid);
        } else if (comparison < 0) {
            return binarySearchHelper(items, title, mid + 1, right);
        } else {
            return binarySearchHelper(items, title, left, mid - 1);
        }
    }
}