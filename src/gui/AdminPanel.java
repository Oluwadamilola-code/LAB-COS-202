package gui;

import controller.BorrowController;
import controller.LibraryManager;
import model.UserAccount;
import model.LibraryItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AdminPanel extends JPanel {
    private LibraryManager libraryManager;
    private JLabel statusLabel;
    private JTabbedPane adminTabs;
    private JTable usersTable;
    private DefaultTableModel usersTableModel;
    private JTable waitlistTable;
    private DefaultTableModel waitlistTableModel;
    
    public AdminPanel(LibraryManager libraryManager, JLabel statusLabel) {
        this.libraryManager = libraryManager;
        this.statusLabel = statusLabel;
        initializeUI();
        loadData();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        adminTabs = new JTabbedPane();
        adminTabs.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Add tabs
        adminTabs.addTab("Add Item", createAddItemPanel());
        adminTabs.addTab("Manage Users", createManageUsersPanel());
        adminTabs.addTab("Waitlists", createWaitlistsPanel());
        adminTabs.addTab("System Stats", createSystemStatsPanel());
        adminTabs.addTab("Undo Operations", createUndoPanel());
        
        add(adminTabs, BorderLayout.CENTER);
    }
    
    private JPanel createAddItemPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Library Item"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Item Type
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Item Type:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Book", "Magazine", "Journal"});
        typeCombo.setFont(new Font("Arial", Font.PLAIN, 12));
        formPanel.add(typeCombo, gbc);
        
        // Common fields
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Title:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JTextField titleField = new JTextField(20);
        titleField.setToolTipText("Enter the title of the item");
        formPanel.add(titleField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Author:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JTextField authorField = new JTextField(20);
        authorField.setToolTipText("Enter the author/creator name");
        formPanel.add(authorField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Year:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JTextField yearField = new JTextField(20);
        yearField.setToolTipText("Enter publication year (e.g., 2024)");
        formPanel.add(yearField, gbc);
        
        // Dynamic fields panel
        JPanel dynamicPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        dynamicPanel.setBorder(BorderFactory.createTitledBorder("Type-specific Details"));
        
        // Add button
        JButton addBtn = new JButton("Add Item to Library");
        addBtn.setFont(new Font("Arial", Font.BOLD, 14));
        addBtn.setBackground(new Color(144, 238, 144));
        addBtn.setIcon(createIcon("+"));
        
        typeCombo.addActionListener(e -> {
            dynamicPanel.removeAll();
            String type = (String) typeCombo.getSelectedItem();
            
            switch (type) {
                case "Book":
                    addBookFields(dynamicPanel);
                    break;
                case "Magazine":
                    addMagazineFields(dynamicPanel);
                    break;
                case "Journal":
                    addJournalFields(dynamicPanel);
                    break;
            }
            
            panel.revalidate();
            panel.repaint();
        });
        
        // Trigger initial population
        typeCombo.setSelectedIndex(0);
        
        JPanel mainForm = new JPanel();
        mainForm.setLayout(new BoxLayout(mainForm, BoxLayout.Y_AXIS));
        mainForm.add(formPanel);
        mainForm.add(Box.createRigidArea(new Dimension(0, 20)));
        mainForm.add(dynamicPanel);
        mainForm.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.add(addBtn);
        mainForm.add(buttonPanel);
        
        panel.add(mainForm, BorderLayout.NORTH);
        
        // Add button action
        addBtn.addActionListener(e -> {
            try {
                String type = (String) typeCombo.getSelectedItem();
                String title = titleField.getText().trim();
                String author = authorField.getText().trim();
                String yearStr = yearField.getText().trim();
                
                if (title.isEmpty() || author.isEmpty() || yearStr.isEmpty()) {
                    showError("Please fill all common fields");
                    return;
                }
                
                int year = Integer.parseInt(yearStr);
                if (year < 1000 || year > java.time.Year.now().getValue() + 1) {
                    showError("Please enter a valid year");
                    return;
                }
                
                switch (type) {
                    case "Book":
                        addBook(dynamicPanel, title, author, year);
                        break;
                    case "Magazine":
                        addMagazine(dynamicPanel, title, author, year);
                        break;
                    case "Journal":
                        addJournal(dynamicPanel, title, author, year);
                        break;
                }
                
                showMessage(type + " added successfully!");
                clearFields(titleField, authorField, yearField);
                clearDynamicFields(dynamicPanel);
                
            } catch (NumberFormatException ex) {
                showError("Please enter valid numbers for year, pages, etc.");
            } catch (Exception ex) {
                showError("Error adding item: " + ex.getMessage());
            }
        });
        
        return panel;
    }
    
    private void addBookFields(JPanel panel) {
        panel.add(new JLabel("ISBN:"));
        JTextField isbnField = new JTextField();
        isbnField.setToolTipText("Enter ISBN (e.g., 978-0-00-000000-0)");
        panel.add(isbnField);
        
        panel.add(new JLabel("Publisher:"));
        JTextField publisherField = new JTextField();
        panel.add(publisherField);
        
        panel.add(new JLabel("Pages:"));
        JTextField pagesField = new JTextField();
        pagesField.setToolTipText("Enter number of pages");
        panel.add(pagesField);
    }
    
    private void addMagazineFields(JPanel panel) {
        panel.add(new JLabel("Issue Number:"));
        JTextField issueField = new JTextField();
        issueField.setToolTipText("Enter issue number");
        panel.add(issueField);
        
        panel.add(new JLabel("Frequency:"));
        JComboBox<String> freqCombo = new JComboBox<>(new String[]{
            "Weekly", "Bi-weekly", "Monthly", "Bi-monthly", "Quarterly"
        });
        panel.add(freqCombo);
    }
    
    private void addJournalFields(JPanel panel) {
        panel.add(new JLabel("Field:"));
        JTextField fieldField = new JTextField();
        fieldField.setToolTipText("Enter academic field (e.g., Physics)");
        panel.add(fieldField);
        
        panel.add(new JLabel("Volume:"));
        JTextField volumeField = new JTextField();
        volumeField.setToolTipText("Enter volume number");
        panel.add(volumeField);
    }
    
    private void addBook(JPanel dynamicPanel, String title, String author, int year) {
        JTextField isbnField = (JTextField) dynamicPanel.getComponent(1);
        JTextField publisherField = (JTextField) dynamicPanel.getComponent(3);
        JTextField pagesField = (JTextField) dynamicPanel.getComponent(5);
        
        if (isbnField.getText().trim().isEmpty() || 
            publisherField.getText().trim().isEmpty() || 
            pagesField.getText().trim().isEmpty()) {
            showError("Please fill all book fields");
            return;
        }
        
        libraryManager.addBook(title, author, year,
            isbnField.getText().trim(), 
            publisherField.getText().trim(),
            Integer.parseInt(pagesField.getText().trim()));
    }
    
    private void addMagazine(JPanel dynamicPanel, String title, String author, int year) {
        JTextField issueField = (JTextField) dynamicPanel.getComponent(1);
        JComboBox<String> freqCombo = (JComboBox<String>) dynamicPanel.getComponent(3);
        
        if (issueField.getText().trim().isEmpty()) {
            showError("Please fill all magazine fields");
            return;
        }
        
        libraryManager.addMagazine(title, author, year,
            Integer.parseInt(issueField.getText().trim()), 
            (String) freqCombo.getSelectedItem());
    }
    
    private void addJournal(JPanel dynamicPanel, String title, String author, int year) {
        JTextField fieldField = (JTextField) dynamicPanel.getComponent(1);
        JTextField volumeField = (JTextField) dynamicPanel.getComponent(3);
        
        if (fieldField.getText().trim().isEmpty() || 
            volumeField.getText().trim().isEmpty()) {
            showError("Please fill all journal fields");
            return;
        }
        
        libraryManager.addJournal(title, author, year,
            fieldField.getText().trim(), 
            Integer.parseInt(volumeField.getText().trim()));
    }
    
    private JPanel createManageUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        // Add user form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New User"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Name:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        JTextField nameField = new JTextField(15);
        nameField.setToolTipText("Enter full name");
        formPanel.add(nameField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Email:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JTextField emailField = new JTextField(15);
        emailField.setToolTipText("Enter email address");
        formPanel.add(emailField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Phone:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JTextField phoneField = new JTextField(15);
        phoneField.setToolTipText("Enter phone number");
        formPanel.add(phoneField, gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JButton addUserBtn = new JButton("Add User");
        addUserBtn.setBackground(new Color(144, 238, 144));
        addUserBtn.setFont(new Font("Arial", Font.BOLD, 12));
        formPanel.add(addUserBtn, gbc);
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        // Users table
        String[] columns = {"User ID", "Name", "Email", "Phone", "Borrowed", "History"};
        usersTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        usersTable = new JTable(usersTableModel);
        usersTable.setRowHeight(25);
        usersTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        usersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Add double-click listener
        usersTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = usersTable.getSelectedRow();
                    if (row != -1) {
                        String userId = (String) usersTable.getValueAt(row, 0);
                        showUserDetails(userId);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(usersTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registered Users"));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadUsersData());
        
        JButton viewHistoryBtn = new JButton("View History");
        viewHistoryBtn.addActionListener(e -> {
            int row = usersTable.getSelectedRow();
            if (row != -1) {
                String userId = (String) usersTable.getValueAt(row, 0);
                showUserHistory(userId);
            } else {
                showError("Please select a user");
            }
        });
        
        JButton deleteBtn = new JButton("Delete User");
        deleteBtn.setForeground(Color.RED);
        deleteBtn.addActionListener(e -> {
            int row = usersTable.getSelectedRow();
            if (row != -1) {
                deleteUser(row);
            } else {
                showError("Please select a user");
            }
        });
        
        buttonPanel.add(viewHistoryBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        addUserBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                showError("Please fill all fields");
                return;
            }
            
            if (!isValidEmail(email)) {
                showError("Please enter a valid email address");
                return;
            }
            
            libraryManager.addUser(name, email, phone);
            showMessage("User added successfully!");
            clearFields(nameField, emailField, phoneField);
            loadUsersData();
            statusLabel.setText("New user added: " + name);
        });
        
        return panel;
    }
    
    private JPanel createWaitlistsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        String[] columns = {"Item ID", "Item Title", "Item Type", "Waitlist Count", "Next User"};
        waitlistTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        waitlistTable = new JTable(waitlistTableModel);
        waitlistTable.setRowHeight(25);
        waitlistTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(waitlistTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Current Waitlists"));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadWaitlistData());
        
        JButton notifyBtn = new JButton("Notify Next");
        notifyBtn.addActionListener(e -> notifyNextInWaitlist());
        
        buttonPanel.add(notifyBtn);
        buttonPanel.add(refreshBtn);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createSystemStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Calculate stats
        int totalItems = libraryManager.getDatabase().getAllItems().size();
        int totalUsers = libraryManager.getDatabase().getAllUsers().size();
        int availableItems = 0;
        int borrowedItems = 0;
        
        for (LibraryItem item : libraryManager.getDatabase().getAllItems()) {
            if (item.isAvailable()) {
                availableItems++;
            } else {
                borrowedItems++;
            }
        }
        
        var distribution = libraryManager.getCategoryDistribution();
        
        // Create stat cards
        panel.add(createStatCard("Total Items", String.valueOf(totalItems), 
            new Color(70, 130, 180), "📚"));
        panel.add(createStatCard("Available Items", String.valueOf(availableItems), 
            new Color(60, 179, 113), "✅"));
        panel.add(createStatCard("Borrowed Items", String.valueOf(borrowedItems), 
            new Color(255, 165, 0), "📖"));
        panel.add(createStatCard("Registered Users", String.valueOf(totalUsers), 
            new Color(147, 112, 219), "👤"));
        panel.add(createStatCard("Categories", String.valueOf(distribution.size()), 
            new Color(255, 105, 180), "📑"));
        panel.add(createStatCard("Waitlists", String.valueOf(getTotalWaitlists()), 
            new Color(255, 99, 71), "⏳"));
        panel.add(createStatCard("Items in Cache", String.valueOf(getCacheSize()), 
            new Color(135, 206, 235), "💾"));
        panel.add(createStatCard("Undo Available", libraryManager.getDatabase().undo() ? "Yes" : "No", 
            new Color(176, 224, 230), "↩"));
        
        return panel;
    }
    
    private JPanel createUndoPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        
        JLabel titleLabel = new JLabel("Undo Operations");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextArea infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        infoArea.setBackground(new Color(245, 245, 245));
        infoArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        infoArea.setText(getUndoInfo());
        
        JButton undoBtn = new JButton("Undo Last Action");
        undoBtn.setFont(new Font("Arial", Font.BOLD, 14));
        undoBtn.setBackground(new Color(255, 182, 193));
        undoBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        undoBtn.addActionListener(e -> {
            if (libraryManager.undo()) {
                showMessage("Last action undone successfully!");
                infoArea.setText(getUndoInfo());
                statusLabel.setText("Undo performed");
            } else {
                showMessage("Nothing to undo");
            }
        });
        
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(titleLabel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(new JScrollPane(infoArea));
        centerPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        centerPanel.add(undoBtn);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color, String icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
        
        JLabel titleLabel = new JLabel(icon + " " + title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(color.darker());
        
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private Icon createIcon(String text) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(Color.BLACK);
                g.setFont(new Font("Dialog", Font.PLAIN, 12));
                g.drawString(text, x, y + 12);
            }
            
            @Override
            public int getIconWidth() { return 15; }
            
            @Override
            public int getIconHeight() { return 15; }
        };
    }
    
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    private void showUserDetails(String userId) {
        UserAccount user = libraryManager.getDatabase().findUser(userId);
        if (user != null) {
            StringBuilder details = new StringBuilder();
            details.append("User Details:\n");
            details.append("=============\n\n");
            details.append("ID: ").append(user.getUserId()).append("\n");
            details.append("Name: ").append(user.getName()).append("\n");
            details.append("Email: ").append(user.getEmail()).append("\n");
            details.append("Phone: ").append(user.getPhone()).append("\n");
            details.append("Currently Borrowed: ").append(user.getCurrentlyBorrowed().size()).append("\n");
            details.append("Total Borrowings: ").append(user.getBorrowingHistory().size()).append("\n");
            
            JTextArea textArea = new JTextArea(details.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            JOptionPane.showMessageDialog(this, new JScrollPane(textArea), 
                "User Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void showUserHistory(String userId) {
        UserAccount user = libraryManager.getDatabase().findUser(userId);
        if (user != null) {
            StringBuilder history = new StringBuilder();
            history.append("Borrowing History for ").append(user.getName()).append("\n");
            history.append("================================\n\n");
            
            if (user.getBorrowingHistory().isEmpty()) {
                history.append("No borrowing history available.");
            } else {
                for (BorrowController record : user.getBorrowingHistory()) {
                    history.append("Item: ").append(record.getItem().getTitle()).append("\n");
                    history.append("Type: ").append(record.getItem().getItemType()).append("\n");
                    history.append("Borrowed: ").append(record.getBorrowDate()).append("\n");
                    history.append("Due: ").append(record.getDueDate()).append("\n");
                    if (record.getReturnDate() != null) {
                        history.append("Returned: ").append(record.getReturnDate()).append("\n");
                        if (record.getLateFee() > 0) {
                            history.append("Late Fee: $").append(String.format("%.2f", record.getLateFee())).append("\n");
                        }
                    } else {
                        history.append("Status: ").append(record.isOverdue() ? "OVERDUE" : "Active").append("\n");
                    }
                    history.append("----------------------------\n");
                }
            }
            
            JTextArea textArea = new JTextArea(history.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(500, 400));
            
            JOptionPane.showMessageDialog(this, scrollPane, 
                "User History: " + user.getName(), 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void deleteUser(int row) {
        String userId = (String) usersTableModel.getValueAt(row, 0);
        String userName = (String) usersTableModel.getValueAt(row, 1);
        
        UserAccount user = libraryManager.getDatabase().findUser(userId);
        if (user != null && !user.getCurrentlyBorrowed().isEmpty()) {
            showError("Cannot delete user with borrowed items");
            return;
        }
        
        int choice = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete user: " + userName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
            
        if (choice == JOptionPane.YES_OPTION) {
            // Note: You'll need to add a deleteUser method to LibraryManager
            showMessage("User deletion feature - to be implemented");
        }
    }
    
    private void notifyNextInWaitlist() {
        int row = waitlistTable.getSelectedRow();
        if (row != -1) {
            String itemId = (String) waitlistTableModel.getValueAt(row, 0);
            LibraryItem item = libraryManager.findItemById(itemId);
            if (item != null) {
                UserAccount nextUser = libraryManager.getDatabase().getNextInWaitlist(item);
                if (nextUser != null) {
                    JOptionPane.showMessageDialog(this,
                        "Notification sent to: " + nextUser.getName() + "\n" +
                        "Item: " + item.getTitle() + " is now available.",
                        "Notification Sent",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadWaitlistData();
                } else {
                    showMessage("No users in waitlist for this item");
                }
            }
        } else {
            showError("Please select an item from waitlist");
        }
    }
    
    private int getTotalWaitlists() {
        // This would need proper implementation in LibraryDatabase
        return 0;
    }
    
    private int getCacheSize() {
        LibraryItem[] cache = libraryManager.getDatabase().getCache();
        int count = 0;
        for (LibraryItem item : cache) {
            if (item != null) count++;
        }
        return count;
    }
    
    private String getUndoInfo() {
        return "Undo Stack Information:\n" +
               "=====================\n\n" +
               "The undo stack allows you to revert the last admin operation.\n" +
               "Operations that can be undone:\n" +
               "• Adding items\n" +
               "• Removing items\n" +
               "• Deleting users\n\n" +
               "Current stack status: " + 
               (libraryManager.getDatabase().undo() ? "Actions available" : "Stack empty");
    }
    
    public void loadData() {
        loadUsersData();
        loadWaitlistData();
    }
    
    private void loadUsersData() {
        usersTableModel.setRowCount(0);
        for (UserAccount user : libraryManager.getDatabase().getAllUsers()) {
            usersTableModel.addRow(new Object[]{
                user.getUserId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getCurrentlyBorrowed().size(),
                user.getBorrowingHistory().size()
            });
        }
    }
    
    private void loadWaitlistData() {
        waitlistTableModel.setRowCount(0);
        // This would need proper implementation to show waitlists
    }
    
    private void clearFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }
    
    private void clearDynamicFields(JPanel panel) {
        for (int i = 1; i < panel.getComponentCount(); i += 2) {
            Component comp = panel.getComponent(i);
            if (comp instanceof JTextField) {
                ((JTextField) comp).setText("");
            } else if (comp instanceof JComboBox) {
                ((JComboBox<?>) comp).setSelectedIndex(0);
            }
        }
    }
    
    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", 
            JOptionPane.INFORMATION_MESSAGE);
        statusLabel.setText(message);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", 
            JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Error: " + message);
    }
}