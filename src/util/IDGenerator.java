package util;

import java.util.concurrent.atomic.AtomicInteger;

public class IDGenerator {
    private static AtomicInteger itemCounter = new AtomicInteger(1000);
    private static AtomicInteger userCounter = new AtomicInteger(1);
    
    public static String generateItemId() {
        return "ITEM" + itemCounter.getAndIncrement();
    }
    
    public static String generateUserId() {
        return String.format("USER%04d", userCounter.getAndIncrement());
    }
    
    public static void resetCounters() {
        itemCounter.set(1000);
        userCounter.set(1);
    }
}