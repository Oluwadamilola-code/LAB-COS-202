package util;

import controller.LibraryDatabase;

import java.io.*;
import java.nio.file.*;

public class FileHandler {
    private static final String DATA_DIR = "data";
    private static final String DATABASE_FILE = DATA_DIR + "/library.dat";
    
    public FileHandler() {
        createDataDirectory();
    }
    
    private void createDataDirectory() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Error creating data directory: " + e.getMessage());
        }
    }
    
    public void saveDatabase(LibraryDatabase database) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(DATABASE_FILE))) {
            oos.writeObject(database);
        } catch (IOException e) {
            System.err.println("Error saving database: " + e.getMessage());
        }
    }
    
    public LibraryDatabase loadDatabase() {
        File file = new File(DATABASE_FILE);
        if (!file.exists()) {
            return new LibraryDatabase();
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(DATABASE_FILE))) {
            return (LibraryDatabase) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading database: " + e.getMessage());
            return new LibraryDatabase();
        }
    }
    
    // Export to JSON format
    public void exportToJSON(String filename, String data) {
        try {
            Files.write(Paths.get(DATA_DIR + "/" + filename), 
                       data.getBytes(), 
                       StandardOpenOption.CREATE, 
                       StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            System.err.println("Error exporting to JSON: " + e.getMessage());
        }
    }
}