package bankmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Arrays;

public class Login extends JFrame implements ActionListener {

    private JButton login, clear, signup;
    private JTextField t1;
    private JPasswordField t2;

    public Login() {
        setTitle("ATM Banking System");
        setSize(800, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        getContentPane().setBackground(Color.WHITE);
        setLayout(null);

        // Bank logo
        java.net.URL imageURL =
                Login.class.getClassLoader()
                        .getResource("icon/bank.jpg");

        if (imageURL != null) {
            ImageIcon original = new ImageIcon(imageURL);
            Image scaled = original.getImage()
                    .getScaledInstance(100, 100, Image.SCALE_SMOOTH);

            JLabel logo = new JLabel(new ImageIcon(scaled));
            logo.setBounds(70, 10, 100, 100);
            add(logo);
        }

        // Heading
        JLabel heading = new JLabel("Welcome to ATM");
        heading.setFont(new Font("SansSerif", Font.BOLD, 36));
        heading.setForeground(new Color(18, 37, 72));
        heading.setBounds(200, 40, 420, 45);
        add(heading);

        // Card number
        JLabel cardLabel = new JLabel("Card No:");
        cardLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        cardLabel.setBounds(120, 150, 170, 35);
        add(cardLabel);

        t1 = new JTextField();
        t1.setBounds(300, 150, 250, 35);
        t1.setFont(new Font("SansSerif", Font.PLAIN, 16));
        add(t1);

        // PIN
        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        pinLabel.setBounds(120, 220, 170, 35);
        add(pinLabel);

        t2 = new JPasswordField();
        t2.setBounds(300, 220, 250, 35);
        t2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        add(t2);

        // Sign-in button
        login = new JButton("SIGN IN");
        styleButton(login, new Color(36, 91, 170));
        login.setBounds(300, 290, 115, 38);
        login.addActionListener(this);
        add(login);

        // Clear button
        clear = new JButton("CLEAR");
        styleButton(clear, new Color(85, 96, 115));
        clear.setBounds(435, 290, 115, 38);
        clear.addActionListener(this);
        add(clear);

        // Signup button
        signup = new JButton("CREATE ACCOUNT");
        styleButton(signup, new Color(18, 37, 72));
        signup.setBounds(300, 345, 250, 38);
        signup.addActionListener(this);
        add(signup);

        // Press Enter to sign in
        getRootPane().setDefaultButton(login);

        setVisible(true);
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == clear) {
            t1.setText("");
            t2.setText("");
            t1.requestFocusInWindow();
        } else if (ae.getSource() == signup) {
            dispose();
            new signup1();
        } else if (ae.getSource() == login) {
            authenticateUser();
        }
    }

    private void authenticateUser() {

        String cardnumber = t1.getText().trim();
        char[] pinChars = t2.getPassword();

        if (cardnumber.isEmpty() || pinChars.length == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your card number and PIN.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            if (cardnumber.isEmpty()) {
                t1.requestFocusInWindow();
            } else {
                t2.requestFocusInWindow();
            }

            Arrays.fill(pinChars, '\0');
            return;
        }

        // Verify login details from signup3
        String query =
                "SELECT cardnumber FROM signup3 "
              + "WHERE cardnumber = ? AND pinnumber = ?";

        login.setEnabled(false);

        try {
            conn db = new conn();

            if (db.c == null || db.c.isClosed()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Database connection is unavailable.",
                        "Connection Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            try (PreparedStatement ps =
                         db.c.prepareStatement(query)) {

                ps.setString(1, cardnumber);

                // Use the entered PIN for verification.
                ps.setString(2, new String(pinChars));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        // Credentials match signup3.
                        JOptionPane.showMessageDialog(
                                this,
                                "Login successful!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        // Open ATM for the authenticated card.
                        new ATM(cardnumber);

                        // Close login after opening ATM.
                        dispose();

                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "Invalid card number or PIN.",
                                "Login Failed",
                                JOptionPane.ERROR_MESSAGE
                        );

                        t2.setText("");
                        t2.requestFocusInWindow();
                    }
                }
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to verify login. Please check "
                            + "your database connection and signup3 table.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to open the ATM screen.",
                    "Application Error",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();

        } finally {
            Arrays.fill(pinChars, '\0');

            if (isDisplayable()) {
                login.setEnabled(true);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}