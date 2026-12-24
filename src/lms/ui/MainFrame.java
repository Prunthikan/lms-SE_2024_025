package lms.ui;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.service.LibraryController;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final LibraryController controller;

    private DefaultTableModel tableModel;
    private JTable itemTable;

    private JComboBox<String> typeComboBox;
    private JComboBox<String> memberComboBox;

    private JTextField idField;
    private JTextField titleField;
    private JTextField detailField;
    private JTextField searchField;

    private JLabel statusLabel;

    private JButton addButton;
    private JButton borrowButton;
    private JButton returnButton;
    private JButton searchButton;
    private JButton loanReportButton;
    private JButton borrowedBooksButton;

    public MainFrame(LibraryController controller){

        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(5, 5));

        // NORTH - Heading
        JPanel northPanel =new JPanel(new BorderLayout());
        JLabel heading =new JLabel("Library Management System", SwingConstants.CENTER);

        heading.setFont(new Font("Arial", Font.BOLD, 22));
        northPanel.add(heading, BorderLayout.NORTH);
        JPanel searchPanel =new JPanel(new FlowLayout(FlowLayout.CENTER));
        searchField =new JTextField(25);
        searchButton =new JButton("Search");
        JButton showAllButton =new JButton("Show All");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        northPanel.add(searchPanel, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);


        // CENTER - Table
        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(itemTable);
        add(scrollPane, BorderLayout.CENTER);

        // WEST
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));

        formPanel.setBorder(new TitledBorder("New Item"));

        typeComboBox = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});

        idField = new JTextField();
        titleField = new JTextField();
        detailField = new JTextField();

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeComboBox);

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);

        addButton = new JButton("Add Item");

        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.add(formPanel, BorderLayout.NORTH);

        add(westPanel, BorderLayout.WEST);

        // SOUTH
        JPanel southPanel = new JPanel(new BorderLayout());

        statusLabel = new JLabel("Ready");
        southPanel.add(statusLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // Member picker
        memberComboBox = new JComboBox<>();

        buttonPanel.add(new JLabel("Member:"));
        buttonPanel.add(memberComboBox);

        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");
        loanReportButton = new JButton("Loan Report");
        borrowedBooksButton = new JButton("Borrowed Books");

        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        buttonPanel.add(loanReportButton);
        buttonPanel.add(borrowedBooksButton);
        southPanel.add(buttonPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        refreshMembers();

        // button
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        searchButton.addActionListener(e -> onSearch());
        searchField.addActionListener(e -> onSearch());
        showAllButton.addActionListener(e ->{
            searchField.setText("");
            refreshTable();
            statusLabel.setText("Showing all items.");
        });
        loanReportButton.addActionListener(e -> showLoanReport());
        borrowedBooksButton.addActionListener(e -> showBorrowedBooks());
        refreshTable();
    }


    private void refreshMembers() {
        memberComboBox.removeAllItems();
        for (Member member : controller.getMembers()) {
            String memberText = member.getMemberId() + " - " + member.getName();
            memberComboBox.addItem(memberText);
        }
    }
    public void refreshTable() {
        refreshTable(controller.getItems());
    }

    // Refresh table
    public void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);
        for (LibraryItem item : controller.getItems()) {
            String type = "";
            String detail = "";
            if (item instanceof Book) {
                Book book = (Book) item;
                type = "Book";
                detail = book.getAuthor();

            }
            else if (item instanceof DVD) {
                DVD dvd = (DVD) item;
                type = "DVD";
                detail = dvd.getDurationMinutes() + " min";

            }
            else if (item instanceof Magazine) {
                Magazine magazine = (Magazine) item;
                type = "Magazine";
                detail = "Issue " + magazine.getIssueNumber();
            }

            String status;

            if (item.isBorrowed()) {
                Member borrower = item.getBorrower();
                if (borrower != null) {
                    status = "On loan: " + borrower.getName();
                }
                else {
                    status = "On loan";
                }

            }
            else {
                status = "Available";
            }

            Object[] row = {item.getId(), item.getTitle(), type, detail, status};
            tableModel.addRow(row);
        }
    }

    // Add item button
    private void onAdd() {

        String type = (String) typeComboBox.getSelectedItem();
        String id = idField.getText();
        String title = titleField.getText();
        String detail = detailField.getText();

        try {
            if (id.isEmpty() || title.isEmpty() || detail.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }
            controller.addItem(type, id, title, detail);
            idField.setText("");
            titleField.setText("");
            detailField.setText("");

            refreshTable();

            statusLabel.setText("Item added successfully.");

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
        }
    }
    private void onSearch(){

        String text =searchField.getText();
        List<LibraryItem> results =controller.search(text);
        refreshTable(results);
        statusLabel.setText(results.size() + " item(s) found.");
    }

    // Borrow button
    private void onBorrow() {

        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table.", "Select Item", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        if (memberComboBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Please select a member.", "Select Member", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String itemId = tableModel.getValueAt(selectedRow, 0).toString();
        String memberText = memberComboBox.getSelectedItem().toString();
        String memberId = memberText.substring(0, memberText.indexOf(" - "));

        try {

            controller.borrow(itemId, memberId);
            statusLabel.setText(itemId + " borrowed by " + memberId);

        }
        catch (ItemNotAvailableException | MemberNotFoundException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Borrow Error", JOptionPane.WARNING_MESSAGE);

        }
        finally {
            refreshTable();
        }
    }

    // Return button
    private void onReturn() {
        int selectedRow = itemTable.getSelectedRow();
        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(this, "Please select an item from the table.", "Select Item", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String itemId = tableModel.getValueAt(selectedRow, 0).toString();

        try {
            controller.giveBack(itemId);
            statusLabel.setText(itemId + " returned successfully.");

        }
        catch (ItemNotAvailableException | MemberNotFoundException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Return Error", JOptionPane.WARNING_MESSAGE);

        }
        finally {
            refreshTable();
        }
    }
    private void showLoanReport() {
        String report = controller.loanReport();
        JOptionPane.showMessageDialog(this, report, "Library Loan Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showBorrowedBooks() {
        List<String> titles = controller.borrowedBookTitles();
        StringBuilder message = new StringBuilder();
        message.append("Borrowed Book Titles:\n\n");
        if (titles.isEmpty()) {
            message.append("No books are currently borrowed.");

        }
        else {
            for (String title : titles) {
                message.append(title).append("\n");
            }
        }
        JOptionPane.showMessageDialog(this, message.toString(), "Borrowed Books", JOptionPane.INFORMATION_MESSAGE);
    }
}

