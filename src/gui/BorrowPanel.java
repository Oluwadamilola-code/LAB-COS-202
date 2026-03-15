package gui;

import controller.BorrowController;
import controller.LibraryManager;
import model.UserAccount;
import model.LibraryItem;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.List;

public class BorrowPanel extends JPanel {
    private LibraryManager libraryManager;
    private JComboBox<LibraryItem> itemCombo;
    private JComboBox<UserAccount> userCombo;
    private JTable transactionsTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JTextField scanField;
    private JRadioButton borrowRadio;
    private JRadioButton returnRadio;
    
    public BorrowPanel(LibraryManager libraryManager, JLabel statusLabel) {
        this.libraryManager = libraryManager;
        this.statusLabel = statusLabel;
        initializeUI();
        loadData();
        setupListeners();
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        
        // Create top panel for transaction type and scanning
        add(createTopPanel(), BorderLayout.NORTH);
        
        // Create center panel for selection and table
        add(createCenterPanel(), BorderLayout.CENTER);
        
        // Create bottom panel for buttons
        add(createButtonPanel(), BorderLayout.SOUTH);
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Transaction Type"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Transaction type radio buttons
        borrowRadio = new JRadioButton("Borrow", true);
        borrowRadio.setFont(new Font("Arial", Font.BOLD, 12));
        borrowRadio.setBackground(new Color(144, 238, 144));
        
        returnRadio = new JRadioButton("Return");
        returnRadio.setFont(new Font("Arial", Font.BOLD, 12));
        returnRadio.setBackground(new Color(255, 182, 193));
        
        ButtonGroup group = new ButtonGroup();
        group.add(borrowRadio);
        group.add(returnRadio);
        
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(borrowRadio, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(returnRadio, gbc);
        
        // Barcode scanner simulation
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Barcode Scan:"), gbc);
        
        gbc.gridx = 4; gbc.gridy = 0;
        gbc.gridwidth = 3;
        scanField = new JTextField(15);
        scanField.setToolTipText("Scan barcode or enter Item ID");
        panel.add(scanField, gbc);
        
        gbc.gridx = 7; gbc.gridy = 0;
        gbc.gridwidth = 1;
        JButton scanBtn = new JButton("Scan");
        scanBtn.addActionListener(e -> processScan());
        panel.add(scanBtn, gbc);
        
        return panel;
    }
    
    private JPanel createCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        
        // Selection panel
        JPanel selectionPanel = new JPanel(new GridBagLayout());
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Select Item and User"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Item selection
        gbc.gridx = 0; gbc.gridy = 0;
        selectionPanel.add(new JLabel("Item:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.gridwidth = 3;
        itemCombo = new JComboBox<>();
        itemCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof LibraryItem) {
                    LibraryItem item = (LibraryItem) value;
                    String status = item.isAvailable() ? "✓ Available" : "✗ Borrowed";
                    Color color = item.isAvailable() ? new Color(0, 100, 0) : Color.RED;
                    setText(String.format("%s (%s) - %s", 
                        item.getTitle(), item.getItemType(), status));
                    setForeground(color);
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        selectionPanel.add(itemCombo, gbc);
        
        // User selection
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        selectionPanel.add(new JLabel("User:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.gridwidth = 3;
        userCombo = new JComboBox<>();
        userCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                if (value instanceof UserAccount) {
                    UserAccount user = (UserAccount) value;
                    int borrowed = user.getCurrentlyBorrowed().size();
                    setText(String.format("%s (%s) - %d item%s", 
                        user.getName(), 
                        user.getUserId(),
                        borrowed,
                        borrowed == 1 ? "" : "s"));
                }
                return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            }
        });
        selectionPanel.add(userCombo, gbc);
        
        // Quick info panel
        gbc.gridx = 4; gbc.gridy = 0;
        gbc.gridheight = 2;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel infoPanel = createInfoPanel();
        infoPanel.setPreferredSize(new Dimension(200, 80));
        selectionPanel.add(infoPanel, gbc);
        
        panel.add(selectionPanel, BorderLayout.NORTH);
        
        // Transactions table
        String[] columns = {"Item ID", "Title", "User", "Borrow Date", "Due Date", "Status", "Days Left"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        transactionsTable = new JTable(tableModel);
        transactionsTable.setRowHeight(30);
        transactionsTable.setFont(new Font("Arial", Font.PLAIN, 12));
        transactionsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        transactionsTable.getTableHeader().setBackground(new Color(240, 240, 240));
        transactionsTable.setSelectionBackground(new Color(184, 207, 229));
        
        // Set column widths
        transactionsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        transactionsTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        transactionsTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        transactionsTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        transactionsTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        transactionsTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        transactionsTable.getColumnModel().getColumn(6).setPreferredWidth(70);
        
        // Add custom renderer
        transactionsTable.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        transactionsTable.getColumnModel().getColumn(6).setCellRenderer(new DaysLeftRenderer());
        
        // Add double-click listener
        transactionsTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = transactionsTable.getSelectedRow();
                    if (row != -1) {
                        showTransactionDetails(row);
                    }
                }
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(transactionsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Current Transactions"));
        scrollPane.setPreferredSize(new Dimension(800, 300));
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panel.setBackground(new Color(245, 245, 245));
        
        JLabel infoTitle = new JLabel(" Quick Info");
        infoTitle.setFont(new Font("Arial", Font.BOLD, 12));
        infoTitle.setForeground(new Color(70, 130, 180));
        
        JLabel totalItems = new JLabel(" Total Items: " + libraryManager.getDatabase().getAllItems().size());
        JLabel availableItems = new JLabel(" Available: " + countAvailableItems());
        JLabel borrowedItems = new JLabel(" Borrowed: " + countBorrowedItems());
        JLabel overdueItems = new JLabel(" Overdue: " + countOverdueItems());
        overdueItems.setForeground(Color.RED);
        
        panel.add(infoTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(totalItems);
        panel.add(availableItems);
        panel.add(borrowedItems);
        panel.add(overdueItems);
        
        return panel;
    }
    
    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panel.setBorder(BorderFactory.createEtchedBorder());
        
        JButton processBtn = new JButton("Process Transaction");
        processBtn.setFont(new Font("Arial", Font.BOLD, 14));
        processBtn.setBackground(new Color(70, 130, 180));
        processBtn.setForeground(Color.WHITE);
        processBtn.addActionListener(e -> processTransaction());
        
        JButton viewHistoryBtn = new JButton("View User History");
        viewHistoryBtn.addActionListener(e -> viewSelectedUserHistory());
        
        JButton checkAvailabilityBtn = new JButton("Check Availability");
        checkAvailabilityBtn.addActionListener(e -> checkItemAvailability());
        
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> {
            loadData();
            statusLabel.setText("Data refreshed");
        });
        
        JButton clearBtn = new JButton("Clear Selection");
        clearBtn.addActionListener(e -> {
            itemCombo.setSelectedIndex(-1);
            userCombo.setSelectedIndex(-1);
            scanField.setText("");
        });
        
        panel.add(processBtn);
        panel.add(viewHistoryBtn);
        panel.add(checkAvailabilityBtn);
        panel.add(refreshBtn);
        panel.add(clearBtn);
        
        return panel;
    }
    
    private void setupListeners() {
        // Update UI based on transaction type
        borrowRadio.addActionListener(e -> {
            itemCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, 
                        int index, boolean isSelected, boolean cellHasFocus) {
                    if (value instanceof LibraryItem) {
                        LibraryItem item = (LibraryItem) value;
                        String status = item.isAvailable() ? "✓ Available" : "✗ Borrowed";
                        setText(String.format("%s (%s) - %s", 
                            item.getTitle(), item.getItemType(), status));
                        if (!isSelected) {
                            setForeground(item.isAvailable() ? new Color(0, 100, 0) : Color.RED);
                        }
                    }
                    return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                }
            });
        });
        
        returnRadio.addActionListener(e -> {
            itemCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, 
                        int index, boolean isSelected, boolean cellHasFocus) {
                    if (value instanceof LibraryItem) {
                        LibraryItem item = (LibraryItem) value;
                        String status = item.isAvailable() ? "Available" : "Borrowed";
                        setText(String.format("%s (%s) - %s", 
                            item.getTitle(), item.getItemType(), status));
                        setForeground(Color.BLACK);
                    }
                    return super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                }
            });
        });
        
        // Enter key in scan field
        scanField.addActionListener(e -> processScan());
    }
    
    private void processScan() {
        String scan = scanField.getText().trim();
        if (scan.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter or scan an Item ID",
                "Scan Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Try to find item by ID
        LibraryItem item = libraryManager.findItemById(scan);
        if (item != null) {
            itemCombo.setSelectedItem(item);
            scanField.setText("");
            statusLabel.setText("Scanned: " + item.getTitle());
            
            // If in return mode, auto-fill user if possible
            if (returnRadio.isSelected()) {
                autoFillUserForReturn(item);
            }
        } else {
            JOptionPane.showMessageDialog(this,
                "Item not found with ID: " + scan,
                "Scan Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void autoFillUserForReturn(LibraryItem item) {
        // Find which user has this item borrowed
        for (UserAccount user : libraryManager.getDatabase().getAllUsers()) {
            if (user.getCurrentlyBorrowed().contains(item)) {
                userCombo.setSelectedItem(user);
                break;
            }
        }
    }
    
    private void processTransaction() {
        if (borrowRadio.isSelected()) {
            handleBorrow();
        } else {
            handleReturn();
        }
    }
    
    private void handleBorrow() {
        LibraryItem selectedItem = (LibraryItem) itemCombo.getSelectedItem();
        UserAccount selectedUser = (UserAccount) userCombo.getSelectedItem();
        
        if (selectedItem == null || selectedUser == null) {
            JOptionPane.showMessageDialog(this,
                "Please select both an item and a user",
                "Selection Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Check if user already has too many items (limit 5)
        if (selectedUser.getCurrentlyBorrowed().size() >= 5) {
            JOptionPane.showMessageDialog(this,
                "User has reached maximum borrowing limit (5 items)",
                "Limit Exceeded",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!selectedItem.isAvailable()) {
            int choice = JOptionPane.showConfirmDialog(this,
                "Item is currently unavailable.\nWould you like to join the waitlist?",
                "Item Unavailable",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (choice == JOptionPane.YES_OPTION) {
                libraryManager.getDatabase().addToWaitlist(selectedItem, selectedUser);
                JOptionPane.showMessageDialog(this,
                    "You have been added to the waitlist.\n" +
                    "Position: " + getWaitlistPosition(selectedItem, selectedUser),
                    "Waitlist Added",
                    JOptionPane.INFORMATION_MESSAGE);
                statusLabel.setText(selectedUser.getName() + " added to waitlist for " + selectedItem.getTitle());
            }
            return;
        }
        
        // Process borrow
        if (libraryManager.borrowItem(selectedItem.getId(), selectedUser.getUserId())) {
            LocalDate dueDate = LocalDate.now().plusDays(14);
            JOptionPane.showMessageDialog(this,
                "Item borrowed successfully!\n\n" +
                "Item: " + selectedItem.getTitle() + "\n" +
                "User: " + selectedUser.getName() + "\n" +
                "Borrow Date: " + LocalDate.now() + "\n" +
                "Due Date: " + dueDate + "\n" +
                "Late Fee: $" + String.format("%.2f", selectedItem.getLateFeePerDay()) + " per day",
                "Borrow Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            statusLabel.setText(selectedUser.getName() + " borrowed " + selectedItem.getTitle());
            loadData();
            updateInfoPanel();
        } else {
            JOptionPane.showMessageDialog(this,
                "Unable to borrow item. Please try again.",
                "Borrow Failed",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void handleReturn() {
        int selectedRow = transactionsTable.getSelectedRow();
        LibraryItem selectedItem = (LibraryItem) itemCombo.getSelectedItem();
        UserAccount selectedUser = (UserAccount) userCombo.getSelectedItem();
        
        if (selectedRow == -1 && (selectedItem == null || selectedUser == null)) {
            JOptionPane.showMessageDialog(this,
                "Please select a transaction from the table OR select an item and user",
                "Selection Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String itemId;
        String userId;
        
        if (selectedRow != -1) {
            // Use selected row from table
            itemId = (String) tableModel.getValueAt(selectedRow, 0);
            String userStr = (String) tableModel.getValueAt(selectedRow, 2);
            userId = extractUserId(userStr);
        } else {
            // Use combo box selections
            itemId = selectedItem.getId();
            userId = selectedUser.getUserId();
        }
        
        if (libraryManager.returnItem(itemId, userId)) {
            LibraryItem item = libraryManager.findItemById(itemId);
            UserAccount user = libraryManager.getDatabase().findUser(userId);
            
            // Calculate late fee if applicable
            double lateFee = 0;
            for (BorrowController record : user.getBorrowingHistory()) {
                if (record.getItem().equals(item) && record.getReturnDate() == null) {
                    lateFee = record.getLateFee();
                    break;
                }
            }
            
            String message = "Item returned successfully!";
            if (lateFee > 0) {
                message += "\n\nLate fee charged: $" + String.format("%.2f", lateFee);
                message += "\nPlease ensure payment is collected.";
            }
            
            // Check if next user in waitlist
            UserAccount nextUser = libraryManager.getDatabase().getNextInWaitlist(item);
            if (nextUser != null) {
                message += "\n\n" + nextUser.getName() + " is next in waitlist for this item.";
            }
            
            JOptionPane.showMessageDialog(this,
                message,
                "Return Success",
                JOptionPane.INFORMATION_MESSAGE);
            
            statusLabel.setText(user.getName() + " returned " + item.getTitle());
            loadData();
            updateInfoPanel();
        } else {
            JOptionPane.showMessageDialog(this,
                "Unable to return item. Please verify the transaction.",
                "Return Failed",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void viewSelectedUserHistory() {
        UserAccount selectedUser = (UserAccount) userCombo.getSelectedItem();
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a user first",
                "Selection Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        showUserHistory(selectedUser);
    }
    
    private void showUserHistory(UserAccount user) {
        StringBuilder history = new StringBuilder();
        history.append("Borrowing History for ").append(user.getName()).append("\n");
        history.append("User ID: ").append(user.getUserId()).append("\n");
        history.append("Email: ").append(user.getEmail()).append("\n");
        history.append("Phone: ").append(user.getPhone()).append("\n");
        history.append("========================================\n\n");
        
        if (user.getBorrowingHistory().isEmpty()) {
            history.append("No borrowing history available.");
        } else {
            int activeCount = 0;
            int returnedCount = 0;
            double totalFees = 0;
            
            for (BorrowController record : user.getBorrowingHistory()) {
                history.append("Item: ").append(record.getItem().getTitle()).append("\n");
                history.append("Type: ").append(record.getItem().getItemType()).append("\n");
                history.append("Borrowed: ").append(record.getBorrowDate()).append("\n");
                history.append("Due: ").append(record.getDueDate()).append("\n");
                
                if (record.getReturnDate() != null) {
                    history.append("Returned: ").append(record.getReturnDate()).append("\n");
                    if (record.getLateFee() > 0) {
                        history.append("Late Fee: $").append(String.format("%.2f", record.getLateFee())).append("\n");
                        totalFees += record.getLateFee();
                    }
                    returnedCount++;
                } else {
                    history.append("Status: ").append(record.isOverdue() ? "OVERDUE" : "Active").append("\n");
                    activeCount++;
                }
                history.append("----------------------------\n");
            }
            
            history.append("\nSUMMARY:\n");
            history.append("Active Borrowings: ").append(activeCount).append("\n");
            history.append("Total Returns: ").append(returnedCount).append("\n");
            history.append("Total Late Fees: $").append(String.format("%.2f", totalFees)).append("\n");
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
    
    private void checkItemAvailability() {
        LibraryItem selectedItem = (LibraryItem) itemCombo.getSelectedItem();
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this,
                "Please select an item first",
                "Selection Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String message = String.format("""
            Availability Check
            =================
            
            Title: %s
            Author: %s
            Type: %s
            ID: %s
            
            Status: %s
            Total Borrow Count: %d
            Late Fee per Day: $%.2f
            """,
            selectedItem.getTitle(),
            selectedItem.getAuthor(),
            selectedItem.getItemType(),
            selectedItem.getId(),
            selectedItem.isAvailable() ? "AVAILABLE" : "BORROWED",
            selectedItem.getBorrowCount(),
            selectedItem.getLateFeePerDay()
        );
        
        if (!selectedItem.isAvailable()) {
            // Check waitlist
            message += "\n\nWaitlist information would appear here.";
        }
        
        JOptionPane.showMessageDialog(this, message, 
            "Item Availability", 
            selectedItem.isAvailable() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }
    
    private void showTransactionDetails(int row) {
        String itemId = (String) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        String user = (String) tableModel.getValueAt(row, 2);
        String borrowDate = (String) tableModel.getValueAt(row, 3);
        String dueDate = (String) tableModel.getValueAt(row, 4);
        String status = (String) tableModel.getValueAt(row, 5);
        String daysLeft = (String) tableModel.getValueAt(row, 6);
        
        String message = String.format("""
            Transaction Details
            ===================
            
            Item ID: %s
            Title: %s
            User: %s
            
            Borrow Date: %s
            Due Date: %s
            Status: %s
            Days Left: %s
            
            Would you like to process a return for this item?
            """,
            itemId, title, user, borrowDate, dueDate, status, daysLeft
        );
        
        int choice = JOptionPane.showConfirmDialog(this, message,
            "Transaction Details",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
            
        if (choice == JOptionPane.YES_OPTION) {
            // Select this transaction for return
            returnRadio.setSelected(true);
            
            // Find and select the user
            String userId = extractUserId(user);
            UserAccount userAccount = libraryManager.getDatabase().findUser(userId);
            if (userAccount != null) {
                userCombo.setSelectedItem(userAccount);
            }
            
            // Find and select the item
            LibraryItem item = libraryManager.findItemById(itemId);
            if (item != null) {
                itemCombo.setSelectedItem(item);
            }
            
            handleReturn();
        }
    }
    
    private String extractUserId(String userStr) {
        int start = userStr.indexOf('(') + 1;
        int end = userStr.indexOf(')');
        if (start > 0 && end > start) {
            return userStr.substring(start, end);
        }
        return "";
    }
    
    private int getWaitlistPosition(LibraryItem item, UserAccount user) {
        // This would need proper implementation
        return 1;
    }
    
    private int countAvailableItems() {
        int count = 0;
        for (LibraryItem item : libraryManager.getDatabase().getAllItems()) {
            if (item.isAvailable()) count++;
        }
        return count;
    }
    
    private int countBorrowedItems() {
        int count = 0;
        for (LibraryItem item : libraryManager.getDatabase().getAllItems()) {
            if (!item.isAvailable()) count++;
        }
        return count;
    }
    
    private int countOverdueItems() {
        int count = 0;
        for (UserAccount user : libraryManager.getDatabase().getAllUsers()) {
            for (BorrowController record : user.getBorrowingHistory()) {
                if (record.isOverdue() && record.getReturnDate() == null) {
                    count++;
                }
            }
        }
        return count;
    }
    
    private void updateInfoPanel() {
        // Refresh the info panel with current stats
        Component centerPanel = ((BorderLayout)getLayout()).getLayoutComponent(BorderLayout.CENTER);
        if (centerPanel instanceof JPanel) {
            JPanel panel = (JPanel) centerPanel;
            Component north = ((BorderLayout)panel.getLayout()).getLayoutComponent(BorderLayout.NORTH);
            if (north instanceof JPanel) {
                JPanel selectionPanel = (JPanel) north;
                /*Component east = ((GridBagLayout)selectionPanel.getLayout()).getLayoutComponent(selectionPanel, 4, 0);
                if (east instanceof JPanel) {
                    selectionPanel.remove(east);
                    JPanel newInfoPanel = createInfoPanel();
                    newInfoPanel.setPreferredSize(new Dimension(200, 80));
                    
                    GridBagConstraints gbc = new GridBagConstraints();
                    gbc.gridx = 4; gbc.gridy = 0;
                    gbc.gridheight = 2;
                    gbc.fill = GridBagConstraints.BOTH;
                    gbc.insets = new Insets(5, 5, 5, 5);
                    ((GridBagLayout)selectionPanel.getLayout()).setConstraints(newInfoPanel, gbc);
                    selectionPanel.add(newInfoPanel);
                    selectionPanel.revalidate();
                    selectionPanel.repaint();
                }*/
            }
        }
    }
    
    public void loadData() {
        // Load items into combo box
        itemCombo.removeAllItems();
        for (LibraryItem item : libraryManager.getDatabase().getAllItems()) {
            itemCombo.addItem(item);
        }
        
        // Load users into combo box
        userCombo.removeAllItems();
        for (UserAccount user : libraryManager.getDatabase().getAllUsers()) {
            userCombo.addItem(user);
        }
        
        // Load transactions table
        refreshTransactions();
    }
    
    private void refreshTransactions() {
        tableModel.setRowCount(0);
        
        LocalDate now = LocalDate.now();
        
        // Get all users and their current borrowings
        for (UserAccount user : libraryManager.getDatabase().getAllUsers()) {
            for (LibraryItem item : user.getCurrentlyBorrowed()) {
                // Find the borrowing record
                for (BorrowController record : user.getBorrowingHistory()) {
                    if (record.getItem().equals(item) && record.getReturnDate() == null) {
                        String status;
                        long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(now, record.getDueDate());
                        
                        if (daysLeft < 0) {
                            status = "OVERDUE";
                        } else if (daysLeft <= 3) {
                            status = "Due Soon";
                        } else {
                            status = "Active";
                        }
                        
                        String daysLeftStr = daysLeft < 0 ? 
                            Math.abs(daysLeft) + " days overdue" : 
                            daysLeft + " days";
                        
                        tableModel.addRow(new Object[]{
                            item.getId(),
                            item.getTitle(),
                            user.getName() + " (" + user.getUserId() + ")",
                            record.getBorrowDate().toString(),
                            record.getDueDate().toString(),
                            status,
                            daysLeftStr
                        });
                        break;
                    }
                }
            }
        }
    }
    
    // Custom renderer for status column
    class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String status = value.toString();
                setText(status);
                
                if (!isSelected) {
                    switch (status) {
                        case "OVERDUE":
                            setForeground(Color.RED);
                            setFont(getFont().deriveFont(Font.BOLD));
                            break;
                        case "Due Soon":
                            setForeground(new Color(255, 140, 0)); // Orange
                            setFont(getFont().deriveFont(Font.BOLD));
                            break;
                        default:
                            setForeground(new Color(0, 100, 0)); // Dark green
                            setFont(getFont().deriveFont(Font.PLAIN));
                    }
                }
            }
            
            return c;
        }
    }
    
    // Custom renderer for days left column
    class DaysLeftRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (value != null) {
                String daysStr = value.toString();
                setText(daysStr);
                setHorizontalAlignment(RIGHT);
                
                if (!isSelected) {
                    if (daysStr.contains("overdue")) {
                        setForeground(Color.RED);
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        int days = Integer.parseInt(daysStr.split(" ")[0]);
                        if (days <= 3) {
                            setForeground(new Color(255, 140, 0));
                        } else {
                            setForeground(Color.BLACK);
                        }
                    }
                }
            }
            
            return c;
        }
    }
}