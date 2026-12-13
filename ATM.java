package bankmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigDecimal;
import java.sql.*;

public class ATM extends JFrame implements ActionListener {

    private final String cardnumber;
    private final conn database;

    private JLabel balanceLabel;
    private JTextArea statementArea;
    private JTextField amountField;
    private JPasswordField pinField;

    private final Color navy = new Color(18, 37, 72);
    private final Color blue = new Color(36, 91, 170);

    public ATM(String cardnumber) {
        this.cardnumber = cardnumber;
        this.database = new conn();

        setTitle("ATM Banking System");
        setSize(950, 570);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                closeConnection();
            }
        });

        createInterface();
        refreshBalance();
        setVisible(true);
    }

    private void createInterface() {
        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(navy);

        JLabel heading = new JLabel(
                "ATM BANKING SYSTEM", SwingConstants.CENTER);
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Arial", Font.BOLD, 23));
        heading.setBorder(
                BorderFactory.createEmptyBorder(25, 10, 20, 10));
        left.add(heading, BorderLayout.NORTH);

        JLabel imageLabel = new JLabel("", SwingConstants.CENTER);
        imageLabel.setOpaque(true);
        imageLabel.setBackground(navy);

        ImageIcon icon = loadATMImage();

        if (icon != null) {
            Image scaled = icon.getImage().getScaledInstance(
                    430, 390, Image.SCALE_SMOOTH);
            imageLabel.setIcon(new ImageIcon(scaled));
        } else {
            imageLabel.setText(
                    "<html><center><font color='white' size='5'>"
                    + "ATM<br><br>WELCOME"
                    + "</font></center></html>");
        }

        left.add(imageLabel, BorderLayout.CENTER);
        add(left);

        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.setBackground(Color.WHITE);
        right.setBorder(
                BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel title = new JLabel(
                "Welcome to Your Account", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(navy);
        right.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBackground(Color.WHITE);

        balanceLabel = new JLabel(
                "Balance: Loading...", SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 18));
        balanceLabel.setForeground(blue);
        center.add(balanceLabel, BorderLayout.NORTH);

        statementArea = new JTextArea();
        statementArea.setEditable(false);
        statementArea.setFont(
                new Font("Monospaced", Font.PLAIN, 12));
        statementArea.setText("Recent transactions appear here.");

        center.add(new JScrollPane(statementArea),
                BorderLayout.CENTER);
        right.add(center, BorderLayout.CENTER);

        JPanel controls = new JPanel(
                new GridLayout(0, 2, 8, 8));
        controls.setBackground(Color.WHITE);

        amountField = new JTextField();
        pinField = new JPasswordField();

        controls.add(new JLabel("Amount:"));
        controls.add(amountField);

        controls.add(new JLabel("New PIN:"));
        controls.add(pinField);

        addButton(controls, "Deposit");
        addButton(controls, "Withdraw");
        addButton(controls, "Balance");
        addButton(controls, "Mini Statement");
        addButton(controls, "Change PIN");
        addButton(controls, "Refresh");
        addButton(controls, "Exit");

        right.add(controls, BorderLayout.SOUTH);
        add(right);
    }

    private ImageIcon loadATMImage() {
        java.net.URL url = getClass().getResource(
                "/bankmanagementsystem/atm.jpg");

        if (url != null) {
            return new ImageIcon(url);
        }

        java.io.File file = new java.io.File("atm.jpg");

        if (file.exists()) {
            return new ImageIcon(file.getAbsolutePath());
        }

        return null;
    }

    private void addButton(JPanel panel, String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(blue);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.addActionListener(this);
        panel.add(button);
    }

    private void refreshBalance() {
        if (database.c == null) {
            balanceLabel.setText("Database unavailable");
            return;
        }

        String sql =
                "SELECT balance FROM bank WHERE cardnumber = ?";

        try (PreparedStatement ps =
                     database.c.prepareStatement(sql)) {

            ps.setString(1, cardnumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    balanceLabel.setText(
                            "Balance: ₹" + rs.getBigDecimal("balance"));
                } else {
                    balanceLabel.setText("Account not found");
                }
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    private void transact(String type) {
        BigDecimal amount;

        try {
            amount = new BigDecimal(amountField.getText().trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0
                    || amount.scale() > 2) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid positive amount with at most "
                            + "two decimal places.");
            return;
        }

        Connection c = database.c;

        if (c == null) {
            showMessage("Database connection unavailable.");
            return;
        }

        try {
            c.setAutoCommit(false);

            BigDecimal balance;

            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT balance FROM bank "
                            + "WHERE cardnumber = ? FOR UPDATE")) {

                ps.setString(1, cardnumber);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Account not found.");
                    }

                    balance = rs.getBigDecimal("balance");
                }
            }

            BigDecimal newBalance;

            if ("Withdraw".equals(type)) {
                if (balance.compareTo(amount) < 0) {
                    c.rollback();
                    showMessage("Insufficient balance.");
                    return;
                }

                newBalance = balance.subtract(amount);
            } else {
                newBalance = balance.add(amount);
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE bank SET balance = ? "
                            + "WHERE cardnumber = ?")) {

                ps.setBigDecimal(1, newBalance);
                ps.setString(2, cardnumber);

                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Balance update failed.");
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO transactions "
                            + "(cardnumber, type, amount, balance) "
                            + "VALUES (?, ?, ?, ?)")) {

                ps.setString(1, cardnumber);
                ps.setString(2, type);
                ps.setBigDecimal(3, amount);
                ps.setBigDecimal(4, newBalance);
                ps.executeUpdate();
            }

            c.commit();

            amountField.setText("");
            refreshBalance();
            loadStatement();

            showMessage(type + " successful!\nNew balance: ₹"
                    + newBalance);

        } catch (SQLException e) {
            rollback(c, e);
            showError(e);
        } finally {
            restoreAutoCommit(c);
        }
    }

    private void loadStatement() {
        if (database.c == null) {
            return;
        }

        String sql = "SELECT type, amount, balance, date "
                + "FROM transactions WHERE cardnumber = ? "
                + "ORDER BY date DESC, id DESC LIMIT 10";

        try (PreparedStatement ps =
                     database.c.prepareStatement(sql)) {

            ps.setString(1, cardnumber);

            try (ResultSet rs = ps.executeQuery()) {
                StringBuilder text = new StringBuilder();
                text.append("RECENT TRANSACTIONS\n\n");

                while (rs.next()) {
                    text.append(rs.getString("date"))
                            .append("\n")
                            .append(rs.getString("type"))
                            .append(" ₹")
                            .append(rs.getBigDecimal("amount"))
                            .append("\nBalance: ₹")
                            .append(rs.getBigDecimal("balance"))
                            .append("\n\n");
                }

                statementArea.setText(text.toString());
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    // PIN is saved ONLY in the login table.
    private void changePIN() {
        char[] pinChars = pinField.getPassword();
        String newPin = new String(pinChars).trim();

        if (!newPin.matches("\\d{4}")) {
            java.util.Arrays.fill(pinChars, '\0');
            showMessage("Enter a valid 4-digit PIN.");
            return;
        }

        Connection c = database.c;

        if (c == null) {
            java.util.Arrays.fill(pinChars, '\0');
            showMessage("Database connection unavailable.");
            return;
        }

        String sql = "UPDATE login SET pinnumber = ? "
                + "WHERE cardnumber = ?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newPin);
            ps.setString(2, cardnumber);

            int rows = ps.executeUpdate();

            if (rows == 1) {
                pinField.setText("");
                showMessage("PIN updated successfully in login table.");
            } else if (rows == 0) {
                showMessage(
                        "No login record found for this card number.");
            } else {
                showMessage(
                        "Multiple login records found. "
                                + "Please check your database.");
            }

        } catch (SQLException e) {
            showError(e);
        } finally {
            java.util.Arrays.fill(pinChars, '\0');
        }
    }

    private void rollback(Connection c, SQLException original) {
        try {
            if (c != null && !c.isClosed()) {
                c.rollback();
            }
        } catch (SQLException e) {
            original.addSuppressed(e);
        }
    }

    private void restoreAutoCommit(Connection c) {
        try {
            if (c != null && !c.isClosed()) {
                c.setAutoCommit(true);
            }
        } catch (SQLException e) {
            showError(e);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "Deposit":
            case "Withdraw":
                transact(e.getActionCommand());
                break;

            case "Balance":
            case "Refresh":
                refreshBalance();
                break;

            case "Mini Statement":
                loadStatement();
                break;

            case "Change PIN":
                changePIN();
                break;

            case "Exit":
                closeConnection();
                dispose();
                break;

            default:
                break;
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage() == null
                        ? "An unexpected error occurred."
                        : e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void closeConnection() {
        try {
            if (database != null
                    && database.c != null
                    && !database.c.isClosed()) {
                database.c.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> new ATM("YOUR_CARD_NUMBER"));
    }
}