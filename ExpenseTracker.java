import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JLabel;
import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExpenseTracker {
    private JFrame frame;
    private JTable table;
    private JTextField dateField;
    private JTextField descField;
    private JTextField amountField;
    private JTextField nameField;
    private int currentAccountId = 0;
    private File accountsFile = new File("accounts.csv");
    private File expensesFile = new File("expenses.csv");

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    new ExpenseTracker();
                    
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ExpenseTracker() {
        if (!accountsFile.exists()) {
            createNewFile(accountsFile);
        }
        if (!expensesFile.exists()) {
            createNewFile(expensesFile);
        }
        initialize();
    }

    public void loadData(DefaultTableModel model, int acId) {
        // Load expenses data from file
        List<String[]> expenses = readFromFile(expensesFile);
        model.setRowCount(0); // Clear the table
        for (String[] expense : expenses) {
            if (Integer.parseInt(expense[0]) == acId) { // Check if the expense belongs to the selected account
                model.addRow(new Object[] { expense[1], expense[2], expense[3] });
            }
        }
    }

    private String[] getAccountDetails(int accountId) {
        // Load accounts data from file and find the account with the specified ID
        List<String[]> accounts = readFromFile(accountsFile);
        for (String[] account : accounts) {
            if (Integer.parseInt(account[0]) == accountId) {
                return new String[] { account[1] };
            }
        }
        return null; // Account not found
    }

    private void addExpense(int accountId, String date, String description, double amount) {
        // Append new expense to expenses file
        String record = accountId + "," + date + "," + description + "," + amount;
        appendToFile(expensesFile, record);
    }

    public void updateComboBox(JComboBox<String> cbx) {
        // Load accounts data from file and update the combo box
        List<String[]> accounts = readFromFile(accountsFile);
        cbx.removeAllItems();
        cbx.addItem("None"); // Default option
        for (String[] account : accounts) {
            cbx.addItem(account[0] + "|" + account[1]);
        }
    }

    private void addAccount(String accountName) {
        // Append new account to accounts file
        int nextId = getNextAccountId();
        String record = nextId + "," + accountName;
        appendToFile(accountsFile, record);
    }

    private int getNextAccountId() {
        // Get the next available account ID
        List<String[]> accounts = readFromFile(accountsFile);
        if (accounts.isEmpty()) {
            return 1; // Start from ID 1 if no accounts exist
        } else {
            return Integer.parseInt(accounts.get(accounts.size() - 1)[0]) + 1;
        }
    }

    private void initialize() {
        frame = new JFrame();
        frame.setBounds(100, 100,600, 400);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().setLayout(null);
        frame.setTitle("Expense Tracker");
        frame.setVisible(true);

        JPanel toppanel = new JPanel();
        toppanel.setBounds(0, 0, 590, 58);
        frame.getContentPane().add(toppanel);
        toppanel.setLayout(null);

        JLabel lblSelectAc = new JLabel("Select A/C:");
        lblSelectAc.setBounds(0, 0, 75, 15);
        toppanel.add(lblSelectAc);

        JComboBox<String> accBox = new JComboBox<>();
        accBox.setBounds(86, 0, 130, 24);
        toppanel.add(accBox);

        JLabel lblName = new JLabel("Name:");
        lblName.setBounds(10, 37, 70, 15);
        toppanel.add(lblName);

        nameField = new JTextField();
        nameField.setColumns(10);
        nameField.setBounds(86, 27, 130, 30);
        toppanel.add(nameField);

        JButton btnAddAc = new JButton("Add A/C");
        btnAddAc.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String name = nameField.getText().trim();
                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please enter an account name.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                addAccount(name);
                nameField.setText("");
                updateComboBox(accBox);
                JOptionPane.showMessageDialog(frame, "Account '" + name + "' added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        btnAddAc.setBounds(223, 27, 117, 30);
        toppanel.add(btnAddAc);

        JButton btnSelect = new JButton("Select");
        btnSelect.setBounds(223, 0, 117, 25);
        toppanel.add(btnSelect);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setEnabled(false);
        scrollPane.setBounds(0, 60, 590, 211);
        frame.getContentPane().add(scrollPane);

        table = new JTable();
        table.setModel(new DefaultTableModel(
            new Object[][] {
                {null, null, null},
            },
            new String[] {
                "Date", "Description", "Amount"
            }
        ));
        scrollPane.setViewportView(table);

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBounds(0, 270, 600, 90);
        frame.getContentPane().add(bottomPanel);
        bottomPanel.setLayout(null);

        JLabel dateLabel = new JLabel("Date:");
        dateLabel.setBounds(0, 5, 50, 15);
        bottomPanel.add(dateLabel);

        dateField = new JTextField();
        dateField.setBounds(50, 5, 114, 30);
        bottomPanel.add(dateField);
        dateField.setColumns(10);

        JLabel descLabel = new JLabel("Description:");
        descLabel.setBounds(180, 5, 90, 15);
        bottomPanel.add(descLabel);

        descField = new JTextField();
        descField.setColumns(10);
        descField.setBounds(270, 5, 114, 30);
        bottomPanel.add(descField);

        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setBounds(390, 5, 70, 15);
        bottomPanel.add(amountLabel);

        amountField = new JTextField();
        amountField.setColumns(10);
        amountField.setBounds(456, 5, 114, 30);
        bottomPanel.add(amountField);

        JButton btnAddExpense = new JButton("Add");
        btnAddExpense.setBounds(239, 39, 117, 25);
        bottomPanel.add(btnAddExpense);

        JLabel lblTotalExpense = new JLabel("Total Expense : ");
        lblTotalExpense.setBounds(22, 75, 120, 15);
        bottomPanel.add(lblTotalExpense);

        JLabel lbltotalAmount = new JLabel("--");
        lbltotalAmount.setBounds(143, 75, 70, 15);
        bottomPanel.add(lbltotalAmount);

        JLabel lblCurrAcc = new JLabel("Current Acc Name:");
        lblCurrAcc.setBounds(270, 76, 130, 15);
        bottomPanel.add(lblCurrAcc);

        JLabel lblAccountName = new JLabel("Account Name");
        lblAccountName.setBounds(412, 76, 130, 15);
        bottomPanel.add(lblAccountName);

        btnSelect.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String accountInfo = (String) accBox.getSelectedItem();
                if (accountInfo == null || accountInfo.equals("None")) {
                    currentAccountId = 0;
                    ((DefaultTableModel) table.getModel()).setRowCount(0);
                    lbltotalAmount.setText("--");
                    lblAccountName.setText("None");
                    return;
                }
                String accountId = accountInfo.split("\\|")[0];
                currentAccountId = Integer.parseInt(accountId);
                loadData((DefaultTableModel) table.getModel(), currentAccountId);
                String[] details = getAccountDetails(currentAccountId);
                if (details != null) {
                    lbltotalAmount.setText(getTotalExpense(currentAccountId));
                    lblAccountName.setText(details[0]);
                }
            }
        });

        btnAddExpense.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (currentAccountId == 0) {
                    JOptionPane.showMessageDialog(frame, "Please select an account first.", "Selection Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String date = dateField.getText().trim();
                String desc = descField.getText().trim();
                String amountStr = amountField.getText().trim();

                if (date.isEmpty() || desc.isEmpty() || amountStr.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Please fill in Date, Description, and Amount.", "Input Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                double amount;
                try {
                    amount = Double.parseDouble(amountStr);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Please enter a valid numeric amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                addExpense(currentAccountId, date, desc, amount);
                loadData((DefaultTableModel) table.getModel(), currentAccountId);
                lbltotalAmount.setText(getTotalExpense(currentAccountId));

                dateField.setText("");
                descField.setText("");
                amountField.setText("");
            }
        });

        updateComboBox(accBox);
    }

    private List<String[]> readFromFile(File file) {
        List<String[]> records = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(",");
                records.add(fields);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return records;
    }

    private void appendToFile(File file, String line) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void createNewFile(File file) {
        try {
            file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getTotalExpense(int accountId) {
        List<String[]> expenses = readFromFile(expensesFile);
        double total = 0;
        for (String[] expense : expenses) {
            if (Integer.parseInt(expense[0]) == accountId) {
                total += Double.parseDouble(expense[3]);
            }
        }
        return String.valueOf(total);
    }
}
