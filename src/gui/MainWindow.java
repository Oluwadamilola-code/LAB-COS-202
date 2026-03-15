package gui;

import controller.BorrowController;
import controller.LibraryManager;
import model.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MainWindow extends JFrame {
    private LibraryManager libraryManager;
    private JTabbedPane tabbedPane;
    private JPanel statusBar;
    private JLabel statusLabel;
    private Timer reminderTimer;
    
    public MainWindow() {
        this.libraryManager = new LibraryManager();
        initializeUI();
        startReminderTimer();
    }
    
    private void initializeUI() {
        setTitle("Smart Library Circulation & Automation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        
        // Set menu bar
        setJMenuBar(createMenuBar());
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Add tabs
        tabbedPane.addTab("View Items", createViewItemsPanel());
        tabbedPane.addTab("Borrow/Return", createBorrowReturnPanel());
        tabbedPane.addTab("Admin", createAdminPanel());
        tabbedPane.addTab("Search & Sort", createSearchSortPanel());
        tabbedPane.addTab("Reports", createReportsPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
        
        // Create status bar
        createStatusBar();
        add(statusBar, BorderLayout.SOUTH);
        
        // Add window listener
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                libraryManager.saveData();
            }
        });
        
        // Set tooltips
        setupTooltips();
        
        // Set keyboard shortcuts
        setupKeyboardShortcuts();
    }
    
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // File menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        
        JMenuItem saveItem = new JMenuItem("Save Data", KeyEvent.VK_S);
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> {
            libraryManager.saveData();
            showMessage("Data saved successfully!");
        });
        
        JMenuItem loadItem = new JMenuItem("Load Data", KeyEvent.VK_L);
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, KeyEvent.CTRL_DOWN_MASK));
        loadItem.addActionListener(e -> {
            libraryManager.loadData();
            showMessage("Data loaded successfully!");
        });
        
        JMenuItem exitItem = new JMenuItem("Exit", KeyEvent.VK_X);
        exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, KeyEvent.ALT_DOWN_MASK));
        exitItem.addActionListener(e -> {
            libraryManager.saveData();
            System.exit(0);
        });
        
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Edit menu
        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);
        
        JMenuItem undoItem = new JMenuItem("Undo", KeyEvent.VK_U);
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, KeyEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(e -> {
            if (libraryManager.undo()) {
                showMessage("Last action undone!");
                refreshAllPanels();
            } else {
                showMessage("Nothing to undo!");
            }
        });
        
        editMenu.add(undoItem);
        
        // Help menu
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setMnemonic(KeyEvent.VK_H);
        
        JMenuItem aboutItem = new JMenuItem("About", KeyEvent.VK_A);
        aboutItem.addActionListener(e -> showAboutDialog());
        
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(helpMenu);
        
        return menuBar;
    }
    
    private JPanel createViewItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Create table
        String[] columns = {"ID", "Title", "Author", "Type", "Year", "Available", "Borrow Count"};
        Object[][] data = getItemsData();
        
        JTable table = new JTable(data, columns);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Add custom renderer for availability
        table.getColumnModel().getColumn(5).setCellRenderer(new AvailabilityRenderer());
        
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Add refresh button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            table.setModel(new javax.swing.table.DefaultTableModel(
                getItemsData(), columns));
        });
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.add(refreshBtn);
        panel.add(topPanel, BorderLayout.NORTH);
        
        return panel;
    }
    
    private JPanel createBorrowReturnPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Use GridBagLayout for the input form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Item ID
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Item ID:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        JTextField itemIdField = new JTextField(15);
        formPanel.add(itemIdField, gbc);
        
        // User ID
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("User ID:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JTextField userIdField = new JTextField(15);
        formPanel.add(userIdField, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 2;
        JButton borrowBtn = new JButton("Borrow");
        borrowBtn.setToolTipText("Borrow an item");
        formPanel.add(borrowBtn, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JButton returnBtn = new JButton("Return");
        returnBtn.setToolTipText("Return an item");
        formPanel.add(returnBtn, gbc);
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        // Current transactions table
        String[] columns = {"Item ID", "Title", "User", "Borrow Date", "Due Date", "Status"};
        Object[][] data = getCurrentTransactions();
        
        JTable transTable = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(transTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Button actions
        borrowBtn.addActionListener(e -> {
            String itemId = itemIdField.getText();
            String userId = userIdField.getText();
            
            if (itemId.isEmpty() || userId.isEmpty()) {
                showError("Please enter both Item ID and User ID");
                return;
            }
            
            if (libraryManager.borrowItem(itemId, userId)) {
                showMessage("Item borrowed successfully!");
                refreshAllPanels();
                itemIdField.setText("");
                userIdField.setText("");
            } else {
                showError("Unable to borrow item. It may be unavailable or IDs are invalid.");
            }
        });
        
        returnBtn.addActionListener(e -> {
            String itemId = itemIdField.getText();
            String userId = userIdField.getText();
            
            if (itemId.isEmpty() || userId.isEmpty()) {
                showError("Please enter both Item ID and User ID");
                return;
            }
            
            if (libraryManager.returnItem(itemId, userId)) {
                showMessage("Item returned successfully!");
                refreshAllPanels();
                itemIdField.setText("");
                userIdField.setText("");
            } else {
                showError("Unable to return item. Please check IDs.");
            }
        });
        
        return panel;
    }
    
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new CardLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Create admin tabs
        JTabbedPane adminTabs = new JTabbedPane();
        
        // Add Item panel
        adminTabs.addTab("Add Item", createAddItemPanel());
        
        // Manage Users panel
        adminTabs.addTab("Manage Users", createManageUsersPanel());
        
        // Waitlists panel
        adminTabs.addTab("Waitlists", createWaitlistsPanel());
        
        panel.add(adminTabs);
        
        return panel;
    }
    
    private JPanel createAddItemPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Item type selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Item Type:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "Magazine", "Journal"});
        panel.add(typeCombo, gbc);
        
        // Common fields
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Title:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JTextField titleField = new JTextField(20);
        panel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Author:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JTextField authorField = new JTextField(20);
        panel.add(authorField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("Year:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JTextField yearField = new JTextField(20);
        panel.add(yearField, gbc);
        
        // Dynamic fields panel
        JPanel dynamicPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(dynamicPanel, gbc);
        
        // Add button
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        JButton addBtn = new JButton("Add Item");
        addBtn.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(addBtn, gbc);
        
        // Update dynamic fields based on type selection
        typeCombo.addActionListener(e -> {
            dynamicPanel.removeAll();
            String type = (String) typeCombo.getSelectedItem();
            
            switch (type) {
                case "Book":
                    dynamicPanel.add(new JLabel("ISBN:"));
                    dynamicPanel.add(new JTextField());
                    dynamicPanel.add(new JLabel("Publisher:"));
                    dynamicPanel.add(new JTextField());
                    dynamicPanel.add(new JLabel("Pages:"));
                    dynamicPanel.add(new JTextField());
                    break;
                case "Magazine":
                    dynamicPanel.add(new JLabel("Issue Number:"));
                    dynamicPanel.add(new JTextField());
                    dynamicPanel.add(new JLabel("Frequency:"));
                    dynamicPanel.add(new JTextField());
                    break;
                case "Journal":
                    dynamicPanel.add(new JLabel("Field:"));
                    dynamicPanel.add(new JTextField());
                    dynamicPanel.add(new JLabel("Volume:"));
                    dynamicPanel.add(new JTextField());
                    break;
            }
            
            panel.revalidate();
            panel.repaint();
        });
        
        // Add button action
        addBtn.addActionListener(e -> {
            try {
                String type = (String) typeCombo.getSelectedItem();
                String title = titleField.getText();
                String author = authorField.getText();
                int year = Integer.parseInt(yearField.getText());
                
                switch (type) {
                    case "Book":
                        JTextField isbnField = (JTextField) dynamicPanel.getComponent(1);
                        JTextField publisherField = (JTextField) dynamicPanel.getComponent(3);
                        JTextField pagesField = (JTextField) dynamicPanel.getComponent(5);
                        
                        libraryManager.addBook(title, author, year,
                            isbnField.getText(), publisherField.getText(),
                            Integer.parseInt(pagesField.getText()));
                        break;
                        
                    case "Magazine":
                        JTextField issueField = (JTextField) dynamicPanel.getComponent(1);
                        JTextField freqField = (JTextField) dynamicPanel.getComponent(3);
                        
                        libraryManager.addMagazine(title, author, year,
                            Integer.parseInt(issueField.getText()), freqField.getText());
                        break;
                        
                    case "Journal":
                        JTextField fieldField = (JTextField) dynamicPanel.getComponent(1);
                        JTextField volumeField = (JTextField) dynamicPanel.getComponent(3);
                        
                        libraryManager.addJournal(title, author, year,
                            fieldField.getText(), Integer.parseInt(volumeField.getText()));
                        break;
                }
                
                showMessage("Item added successfully!");
                clearFields(titleField, authorField, yearField);
                
            } catch (NumberFormatException ex) {
                showError("Please enter valid numbers for year, pages, etc.");
            } catch (Exception ex) {
                showError("Error adding item: " + ex.getMessage());
            }
        });
        
        return panel;
    }
    
    private JPanel createManageUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // Add user form
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        JTextField nameField = new JTextField(15);
        formPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JTextField emailField = new JTextField(15);
        formPanel.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Phone:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JTextField phoneField = new JTextField(15);
        formPanel.add(phoneField, gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JButton addUserBtn = new JButton("Add User");
        formPanel.add(addUserBtn, gbc);
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        // Users list
        String[] columns = {"User ID", "Name", "Email", "Phone", "Borrowed Items"};
        Object[][] data = getUsersData();
        
        JTable userTable = new JTable(data, columns);
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        addUserBtn.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                showError("Please fill all fields");
                return;
            }
            
            libraryManager.addUser(name, email, phone);
            showMessage("User added successfully!");
            clearFields(nameField, emailField, phoneField);
            refreshAllPanels();
        });
        
        return panel;
    }
    
    private JPanel createWaitlistsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Waitlists feature - Coming soon", SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }
    
    private JPanel createSearchSortPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Search panel
        JPanel searchPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        searchPanel.add(new JLabel("Search:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.gridwidth = 2;
        JTextField searchField = new JTextField(20);
        searchField.setToolTipText("Enter search query");
        searchPanel.add(searchField, gbc);
        
        gbc.gridx = 3; gbc.gridy = 0;
        gbc.gridwidth = 1;
        JComboBox<String> searchTypeCombo = new JComboBox<>(new String[]{"Title", "Author", "Type"});
        searchPanel.add(searchTypeCombo, gbc);
        
        gbc.gridx = 4; gbc.gridy = 0;
        JButton searchBtn = new JButton("Search");
        searchBtn.setToolTipText("Click to search");
        searchPanel.add(searchBtn, gbc);
        
        gbc.gridx = 5; gbc.gridy = 0;
        JCheckBox recursiveCheck = new JCheckBox("Recursive Search");
        searchPanel.add(recursiveCheck, gbc);
        
        // Sort panel
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sortPanel.add(new JLabel("Sort by:"));
        
        JComboBox<String> sortCriteriaCombo = new JComboBox<>(new String[]{"title", "author", "year"});
        sortPanel.add(sortCriteriaCombo);
        
        sortPanel.add(new JLabel("Algorithm:"));
        JComboBox<String> algorithmCombo = new JComboBox<>(new String[]{
            "Selection Sort", "Insertion Sort", "Merge Sort", "Quick Sort"
        });
        sortPanel.add(algorithmCombo);
        
        JButton sortBtn = new JButton("Sort");
        sortBtn.setToolTipText("Click to sort");
        sortPanel.add(sortBtn);
        
        // Combine search and sort panels
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(searchPanel);
        topPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        topPanel.add(sortPanel);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // Results table
        String[] columns = {"ID", "Title", "Author", "Type", "Year", "Available"};
        Object[][] data = getItemsData();
        
        JTable resultsTable = new JTable(data, columns);
        resultsTable.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(resultsTable);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Search action
        searchBtn.addActionListener(e -> {
            String query = searchField.getText();
            String searchType = ((String) searchTypeCombo.getSelectedItem()).toLowerCase();
            
            List<LibraryItem> results;
            if (recursiveCheck.isSelected()) {
                results = libraryManager.recursiveSearch(query, searchType);
            } else {
                results = libraryManager.searchItems(query, searchType);
            }
            
            updateResultsTable(resultsTable, results);
        });
        
        // Sort action
        sortBtn.addActionListener(e -> {
            String criteria = (String) sortCriteriaCombo.getSelectedItem();
            String algorithm = (String) algorithmCombo.getSelectedItem();
            
            List<LibraryItem> sorted = libraryManager.sortItems(criteria, algorithm);
            updateResultsTable(resultsTable, sorted);
            showMessage("Sorted using " + algorithm);
        });
        
        // Real-time search (as you type)
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { search(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { search(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { search(); }
            
            private void search() {
                String query = searchField.getText();
                if (query.length() >= 2) { // Search after 2 characters
                    String searchType = ((String) searchTypeCombo.getSelectedItem()).toLowerCase();
                    List<LibraryItem> results = libraryManager.searchItems(query, searchType);
                    updateResultsTable(resultsTable, results);
                }
            }
        });
        
        return panel;
    }
    
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JTabbedPane reportTabs = new JTabbedPane();
        
        // Most Borrowed Items
        reportTabs.addTab("Most Borrowed", createMostBorrowedPanel());
        
        // Overdue Items
        reportTabs.addTab("Overdue Items", createOverduePanel());
        
        // Category Distribution
        reportTabs.addTab("Category Distribution", createCategoryPanel());
        
        panel.add(reportTabs, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMostBorrowedPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Title", "Author", "Type", "Borrow Count"};
        List<LibraryItem> items = libraryManager.getMostBorrowedItems(10);
        Object[][] data = new Object[items.size()][4];
        
        for (int i = 0; i < items.size(); i++) {
            LibraryItem item = items.get(i);
            data[i][0] = item.getTitle();
            data[i][1] = item.getAuthor();
            data[i][2] = item.getItemType();
            data[i][3] = item.getBorrowCount();
        }
        
        JTable table = new JTable(data, columns);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createOverduePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"User", "Item", "Days Overdue", "Late Fee"};
        List<UserAccount> users = libraryManager.getUsersWithOverdueItems();
        Object[][] data = new Object[users.size()][4];
        
        for (int i = 0; i < users.size(); i++) {
            UserAccount user = users.get(i);
            data[i][0] = user.getName();
            data[i][1] = user.getCurrentlyBorrowed().size() + " items";
            data[i][2] = "Varies";
            data[i][3] = "$" + String.format("%.2f", calculateUserLateFees(user));
        }
        
        JTable table = new JTable(data, columns);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Add total fees
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        double totalFees = libraryManager.calculateTotalOverdueFees();
        bottomPanel.add(new JLabel("Total Outstanding Fees: $" + String.format("%.2f", totalFees)));
        panel.add(bottomPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createCategoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String[] columns = {"Category", "Count"};
        var distribution = libraryManager.getCategoryDistribution();
        Object[][] data = new Object[distribution.size()][2];
        
        int i = 0;
        for (var entry : distribution.entrySet()) {
            data[i][0] = entry.getKey();
            data[i][1] = entry.getValue();
            i++;
        }
        
        JTable table = new JTable(data, columns);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        // Add recursive count option
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton recursiveCountBtn = new JButton("Calculate Total (Recursive)");
        recursiveCountBtn.addActionListener(e -> {
            int total = 0;
            for (String category : distribution.keySet()) {
                total += libraryManager.recursiveCountByCategory(category);
            }
            showMessage("Total items (recursive count): " + total);
        });
        topPanel.add(recursiveCountBtn);
        panel.add(topPanel, BorderLayout.NORTH);
        
        return panel;
    }
    
    private void createStatusBar() {
        statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setBackground(new Color(240, 240, 240));
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        
        JLabel dateLabel = new JLabel(new java.util.Date().toString());
        dateLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        
        statusBar.add(statusLabel);
        statusBar.add(Box.createHorizontalGlue());
        statusBar.add(dateLabel);
    }
    
    private void startReminderTimer() {
        reminderTimer = new Timer(60000, e -> checkOverdueReminders());
        reminderTimer.start();
    }
    
    private void checkOverdueReminders() {
        List<UserAccount> overdueUsers = libraryManager.getUsersWithOverdueItems();
        if (!overdueUsers.isEmpty()) {
            statusLabel.setText("Reminder: " + overdueUsers.size() + " users have overdue items");
            if (overdueUsers.size() > 0) {
                JOptionPane.showMessageDialog(this,
                    "There are " + overdueUsers.size() + " users with overdue items!",
                    "Overdue Reminder",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }
    
    private void setupTooltips() {
        // Tooltips are set directly on components
    }
    
    private void setupKeyboardShortcuts() {
        // Keyboard shortcuts set in menu creation
    }
    
    private Object[][] getItemsData() {
        List<LibraryItem> items = libraryManager.getDatabase().getAllItems();
        Object[][] data = new Object[items.size()][7];
        
        for (int i = 0; i < items.size(); i++) {
            LibraryItem item = items.get(i);
            data[i][0] = item.getId();
            data[i][1] = item.getTitle();
            data[i][2] = item.getAuthor();
            data[i][3] = item.getItemType();
            data[i][4] = item.getYear();
            data[i][5] = item.isAvailable() ? "Yes" : "No";
            data[i][6] = item.getBorrowCount();
        }
        
        return data;
    }
    
    private Object[][] getCurrentTransactions() {
        // Simplified - would need to track current borrowings
        return new Object[0][6];
    }
    
    private Object[][] getUsersData() {
        List<UserAccount> users = libraryManager.getDatabase().getAllUsers();
        Object[][] data = new Object[users.size()][5];
        
        for (int i = 0; i < users.size(); i++) {
            UserAccount user = users.get(i);
            data[i][0] = user.getUserId();
            data[i][1] = user.getName();
            data[i][2] = user.getEmail();
            data[i][3] = user.getPhone();
            data[i][4] = user.getCurrentlyBorrowed().size();
        }
        
        return data;
    }
    
    private double calculateUserLateFees(UserAccount user) {
        double total = 0;
        for (BorrowController record : user.getBorrowingHistory()) {
            if (record.isOverdue()) {
                total += record.calculateDaysLate() * record.getItem().getLateFeePerDay();
            }
        }
        return total;
    }
    
    private void updateResultsTable(JTable table, List<LibraryItem> items) {
        String[] columns = {"ID", "Title", "Author", "Type", "Year", "Available"};
        Object[][] data = new Object[items.size()][6];
        
        for (int i = 0; i < items.size(); i++) {
            LibraryItem item = items.get(i);
            data[i][0] = item.getId();
            data[i][1] = item.getTitle();
            data[i][2] = item.getAuthor();
            data[i][3] = item.getItemType();
            data[i][4] = item.getYear();
            data[i][5] = item.isAvailable() ? "Yes" : "No";
        }
        
        table.setModel(new javax.swing.table.DefaultTableModel(data, columns));
    }
    
    private void refreshAllPanels() {
        // Refresh all tabs
        tabbedPane.setComponentAt(0, createViewItemsPanel());
        tabbedPane.setComponentAt(1, createBorrowReturnPanel());
        tabbedPane.setComponentAt(2, createAdminPanel());
        tabbedPane.setComponentAt(3, createSearchSortPanel());
        tabbedPane.setComponentAt(4, createReportsPanel());
    }
    
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", 
            JOptionPane.INFORMATION_MESSAGE);
        statusLabel.setText(message);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", 
            JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Error: " + message);
    }
    
    private void showAboutDialog() {
        String about = """
            Smart Library Circulation & Automation System
            Version 1.0
            
            Features:
            • Advanced OOP Design
            • Multiple Search Algorithms
            • Sorting with Multiple Algorithms
            • Recursive Operations
            • Waitlist Management
            • Undo Functionality
            • Reports Generation
            • Data Persistence
            
            Developed for COS 202
            """;
        
        JOptionPane.showMessageDialog(this, about, "About SLCAS", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }
}

// Custom renderer for availability column
class AvailabilityRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
    public AvailabilityRenderer() {
        setOpaque(true);
        setHorizontalAlignment(CENTER);
    }
    
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {
        setText(value.toString());
        
        if ("Yes".equals(value)) {
            setBackground(new Color(200, 255, 200)); // Light green
            setForeground(Color.BLACK);
        } else {
            setBackground(new Color(255, 200, 200)); // Light red
            setForeground(Color.BLACK);
        }
        
        return this;
    }
}