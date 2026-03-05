import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

class Book {
    String name;
    String author;
    int quantity;
    double price;

    Book(String name, String author, int quantity, double price) {
        this.name = name;
        this.author = author;
        this.quantity = quantity;
        this.price = price;
    }
}

public class BookPortal {
    JFrame frame;
    CardLayout cardLayout;
    JPanel mainPanel;
    HashMap<String, Book> bookDatabase = new HashMap<>();

    JTextField idField, passField;
    JTextField bookNameField, bookAuthorField, bookQtyField, bookPriceField;
    JTextField customerNameField, customerAgeField;
    JTextField searchField, qtyWantField;
    JTextArea resultArea;

    JPanel paymentPanel;
    JComboBox<String> paymentMethod;
    JTextField transactionIDField;
    String currentBookName;
    int selectedQty;
    double totalPrice;

    public BookPortal() {
        frame = new JFrame("Book System - Admin & Customer");
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(roleSelectionPage(), "RoleSelect");
        mainPanel.add(adminLoginPage(), "AdminLogin");
        mainPanel.add(addBookPage(), "AddBook");
        mainPanel.add(customerLoginPage(), "CustomerLogin");
        mainPanel.add(bookSearchPage(), "BookSearch");
        mainPanel.add(paymentPage(), "Payment");

        frame.add(mainPanel);
        frame.setSize(550, 450);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    JPanel roleSelectionPage() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 10, 10));
        JLabel label = new JLabel("Are you an Authorized Member or a Customer?", SwingConstants.CENTER);
        JButton adminBtn = new JButton("Authorized Member");
        JButton customerBtn = new JButton("Customer");

        adminBtn.addActionListener(e -> cardLayout.show(mainPanel, "AdminLogin"));
        customerBtn.addActionListener(e -> cardLayout.show(mainPanel, "CustomerLogin"));

        panel.add(label);
        panel.add(adminBtn);
        panel.add(customerBtn);
        return panel;
    }

    JPanel adminLoginPage() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.add(new JLabel("Enter ID:"));
        idField = new JTextField();
        panel.add(idField);

        panel.add(new JLabel("Enter Password:"));
        passField = new JPasswordField();
        panel.add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> {
            String id = idField.getText().trim();
            String pass = passField.getText().trim();
            if (id.equals("24-12") && pass.equals("12#%")) {
                cardLayout.show(mainPanel, "AddBook");
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid ID or Password!");
            }
        });

        panel.add(new JLabel());
        panel.add(loginBtn);
        return panel;
    }

    JPanel addBookPage() {
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));

        bookNameField = new JTextField();
        bookAuthorField = new JTextField();
        bookQtyField = new JTextField();
        bookPriceField = new JTextField();

        panel.add(new JLabel("Book Name:"));
        panel.add(bookNameField);

        panel.add(new JLabel("Author:"));
        panel.add(bookAuthorField);

        panel.add(new JLabel("Quantity:"));
        panel.add(bookQtyField);

        panel.add(new JLabel("Price:"));
        panel.add(bookPriceField);

        JButton addBtn = new JButton("Add Book");
        addBtn.addActionListener(e -> {
            String name = bookNameField.getText().trim().toLowerCase();
            String author = bookAuthorField.getText().trim();
            int qty = Integer.parseInt(bookQtyField.getText().trim());
            double price = Double.parseDouble(bookPriceField.getText().trim());

            bookDatabase.put(name, new Book(name, author, qty, price));
            JOptionPane.showMessageDialog(frame, "Book added successfully!");
            bookNameField.setText(""); bookAuthorField.setText("");
            bookQtyField.setText(""); bookPriceField.setText("");
        });

        JButton backBtn = new JButton("Back");
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "RoleSelect"));

        panel.add(addBtn);
        panel.add(backBtn);
        return panel;
    }

    JPanel customerLoginPage() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        customerNameField = new JTextField();
        customerAgeField = new JTextField();

        panel.add(new JLabel("Enter Your Name:"));
        panel.add(customerNameField);

        panel.add(new JLabel("Enter Your Age:"));
        panel.add(customerAgeField);

        JButton nextBtn = new JButton("Next");
        nextBtn.addActionListener(e -> cardLayout.show(mainPanel, "BookSearch"));

        panel.add(new JLabel());
        panel.add(nextBtn);
        return panel;
    }

    JPanel bookSearchPage() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel topPanel = new JPanel(new GridLayout(4, 2, 5, 5));

        searchField = new JTextField();
        qtyWantField = new JTextField();
        resultArea = new JTextArea();
        resultArea.setEditable(false);

        topPanel.add(new JLabel("Enter Book Name:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("How many copies you want?"));
        topPanel.add(qtyWantField);

        JButton searchBtn = new JButton("Search & Calculate");
        JButton buyBtn = new JButton("Proceed to Buy");

        searchBtn.addActionListener(e -> {
            String bookName = searchField.getText().trim().toLowerCase();
            int wantedQty = Integer.parseInt(qtyWantField.getText().trim());
            currentBookName = bookName;

            if (bookDatabase.containsKey(bookName)) {
                Book book = bookDatabase.get(bookName);
                if (book.quantity >= wantedQty) {
                    selectedQty = wantedQty;
                    totalPrice = selectedQty * book.price;
                    resultArea.setText("Available!\nTotal Price: " + totalPrice);
                } else if (book.quantity > 0) {
                    resultArea.setText("Only " + book.quantity + " copies are available.\nWant to buy that instead?");
                    selectedQty = book.quantity;
                    totalPrice = selectedQty * book.price;
                } else {
                    resultArea.setText("Book out of stock.");
                }
            } else {
                resultArea.setText("Book not available.\nThanks for visiting us.");
            }
        });

        buyBtn.addActionListener(e -> {
            if (selectedQty > 0) {
                cardLayout.show(mainPanel, "Payment");
            } else {
                JOptionPane.showMessageDialog(frame, "Please select a valid quantity.");
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.add(searchBtn);
        btnPanel.add(buyBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(resultArea), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    JPanel paymentPage() {
        paymentPanel = new JPanel(new GridLayout(5, 2, 10, 10));

        paymentPanel.add(new JLabel("Select Payment Method:"));
        paymentMethod = new JComboBox<>(new String[]{"bKash", "Nagad"});
        paymentPanel.add(paymentMethod);

        paymentPanel.add(new JLabel("Transaction ID:"));
        transactionIDField = new JTextField();
        paymentPanel.add(transactionIDField);

        JButton confirmBtn = new JButton("Confirm Payment");
        confirmBtn.addActionListener(e -> {
            String method = (String) paymentMethod.getSelectedItem();
            String txnId = transactionIDField.getText().trim();

            if (!txnId.isEmpty()) {
                Book book = bookDatabase.get(currentBookName);
                book.quantity -= selectedQty;
                JOptionPane.showMessageDialog(frame, "Payment successful via " + method +
                        "\nPurchase Complete!\nTotal Paid: " + totalPrice);
                cardLayout.show(mainPanel, "RoleSelect");
            } else {
                JOptionPane.showMessageDialog(frame, "Please enter Transaction ID.");
            }
        });

        paymentPanel.add(new JLabel());
        paymentPanel.add(confirmBtn);
        return paymentPanel;
    }

    public static void main(String[] args) {
        new BookPortal();
    }
}
