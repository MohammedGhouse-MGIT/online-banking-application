package bankmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.security.SecureRandom;
import java.sql.*;

public class signup3 extends JFrame implements ActionListener {

    private JRadioButton r1, r2, r3, r4;
    private JCheckBox c1, c2, c3, c4, c5, c6, c7;
    private JButton Submit, cancel;

    public signup3() {
        setTitle("Account Application Form - Page 3");
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel l1 = new JLabel("Page 3: Account Details");
        l1.setFont(new Font("Raleway", Font.BOLD, 22));
        l1.setBounds(280, 40, 400, 40);
        add(l1);

        JLabel type = new JLabel("Account Type:");
        type.setFont(new Font("Raleway", Font.BOLD, 22));
        type.setBounds(100, 140, 200, 30);
        add(type);

        r1 = new JRadioButton("Saving Account");
        r2 = new JRadioButton("Fixed Deposit Account");
        r3 = new JRadioButton("Current Account");
        r4 = new JRadioButton("Recurring Deposit Account");

        JRadioButton[] radios = {r1, r2, r3, r4};

        int[][] positions = {
            {100, 180, 200, 25},
            {350, 180, 250, 25},
            {100, 220, 250, 25},
            {350, 220, 300, 25}
        };

        ButtonGroup groupaccount = new ButtonGroup();

        for (int i = 0; i < radios.length; i++) {
            radios[i].setFont(new Font("Raleway", Font.BOLD, 16));
            radios[i].setBackground(Color.WHITE);
            radios[i].setBounds(
                positions[i][0], positions[i][1],
                positions[i][2], positions[i][3]
            );

            groupaccount.add(radios[i]);
            add(radios[i]);
        }

        JLabel card = new JLabel("Card No:");
        card.setFont(new Font("Raleway", Font.BOLD, 22));
        card.setBounds(100, 300, 200, 30);
        add(card);

        JLabel number = new JLabel("XXXX-XXXX-XXXX-XXXX");
        number.setFont(new Font("Raleway", Font.BOLD, 22));
        number.setBounds(330, 300, 350, 30);
        add(number);

        JLabel pin = new JLabel("PIN:");
        pin.setFont(new Font("Raleway", Font.BOLD, 22));
        pin.setBounds(100, 370, 200, 30);
        add(pin);

        JLabel pnumber = new JLabel("XXXX");
        pnumber.setFont(new Font("Raleway", Font.BOLD, 22));
        pnumber.setBounds(330, 370, 300, 30);
        add(pnumber);

        JLabel services = new JLabel("Services Required:");
        services.setFont(new Font("Raleway", Font.BOLD, 22));
        services.setBounds(100, 450, 250, 30);
        add(services);

        c1 = new JCheckBox("ATM CARD");
        c2 = new JCheckBox("Internet Banking");
        c3 = new JCheckBox("Mobile Banking");
        c4 = new JCheckBox("Email & SMS Alerts");
        c5 = new JCheckBox("Check Book");
        c6 = new JCheckBox("E-Statement");

        JCheckBox[] checks = {c1, c2, c3, c4, c5, c6};

        int[][] checkPositions = {
            {100, 500, 200, 30},
            {350, 500, 220, 30},
            {100, 550, 200, 30},
            {350, 550, 230, 30},
            {100, 600, 200, 30},
            {350, 600, 200, 30}
        };

        for (int i = 0; i < checks.length; i++) {
            checks[i].setBackground(Color.WHITE);
            checks[i].setFont(new Font("Raleway", Font.BOLD, 16));
            checks[i].setBounds(
                checkPositions[i][0], checkPositions[i][1],
                checkPositions[i][2], checkPositions[i][3]
            );
            add(checks[i]);
        }

        c7 = new JCheckBox(
            "I hereby declare that the above details are correct"
        );
        c7.setBackground(Color.WHITE);
        c7.setFont(new Font("Raleway", Font.BOLD, 14));
        c7.setBounds(100, 650, 620, 30);
        add(c7);

        Submit = new JButton("Submit");
        Submit.setBackground(Color.BLACK);
        Submit.setForeground(Color.WHITE);
        Submit.setFont(new Font("Raleway", Font.BOLD, 14));
        Submit.setBounds(250, 700, 100, 30);
        Submit.addActionListener(this);
        add(Submit);

        cancel = new JButton("Cancel");
        cancel.setBackground(Color.BLACK);
        cancel.setForeground(Color.WHITE);
        cancel.setFont(new Font("Raleway", Font.BOLD, 14));
        cancel.setBounds(390, 700, 100, 30);
        cancel.addActionListener(this);
        add(cancel);

        setSize(850, 820);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == cancel) {
            dispose();
            return;
        }

        if (ae.getSource() != Submit) {
            return;
        }

        String accountType = null;

        if (r1.isSelected()) {
            accountType = "Saving Account";
        } else if (r2.isSelected()) {
            accountType = "Fixed Deposit Account";
        } else if (r3.isSelected()) {
            accountType = "Current Account";
        } else if (r4.isSelected()) {
            accountType = "Recurring Deposit Account";
        }

        if (accountType == null) {
            JOptionPane.showMessageDialog(
                this,
                "Please select an account type."
            );
            return;
        }

        if (!c7.isSelected()) {
            JOptionPane.showMessageDialog(
                this,
                "Please accept the declaration."
            );
            return;
        }

        StringBuilder facility = new StringBuilder();

        if (c1.isSelected()) facility.append("ATM CARD, ");
        if (c2.isSelected()) facility.append("Internet Banking, ");
        if (c3.isSelected()) facility.append("Mobile Banking, ");
        if (c4.isSelected()) facility.append("Email & SMS Alerts, ");
        if (c5.isSelected()) facility.append("Check Book, ");
        if (c6.isSelected()) facility.append("E-Statement, ");

        String facilities = facility.toString();

        if (facilities.endsWith(", ")) {
            facilities = facilities.substring(
                0, facilities.length() - 2
            );
        }

        SecureRandom random = new SecureRandom();

        String cardnumber = "50409360"
            + String.format("%08d", random.nextInt(100000000));

        String pinnumber = String.format(
            "%04d", random.nextInt(10000)
        );

        String query =
            "INSERT INTO signup3 "
            + "(accountType, cardnumber, pinnumber, facility) "
            + "VALUES (?, ?, ?, ?)";

        try {
            conn db = new conn();

            if (db.c == null || db.c.isClosed()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Database connection is not available."
                );
                return;
            }

            try (PreparedStatement ps =
                     db.c.prepareStatement(query)) {

                ps.setString(1, accountType);
                ps.setString(2, cardnumber);
                ps.setString(3, pinnumber);
                ps.setString(4, facilities);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Account details saved successfully!\n"
                        + "Card Number: " + cardnumber
                        + "\nPIN: " + pinnumber
                    );

                    // Close the current signup window.
                    dispose();

                 
                } else {
                    JOptionPane.showMessageDialog(
                        this,
                        "Account details could not be saved."
                    );
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage()
            );
            e.printStackTrace();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                this,
                "Error: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new signup3());
    }
}