package bankmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class signup1 extends JFrame implements ActionListener {

    private JTextField t1, t2, t3, t5, t7, t8, t9, t10;
    private JRadioButton male, female, married, unmarried, other;
    private JButton next, cancel;
    private ButtonGroup gendergroup, status;

    public signup1() {
        setTitle("Bank Management System - Application Form");
        setSize(850, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(new Color(245, 248, 252));
        setLayout(null);

        // Header
        JPanel header = new JPanel(null);
        header.setBackground(new Color(15, 40, 75));
        header.setBounds(0, 0, 850, 115);
        add(header);

        JLabel title = new JLabel("BANK APPLICATION");
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setBounds(40, 20, 600, 40);
        header.add(title);

        JLabel subtitle = new JLabel("PAGE 1  |  PERSONAL DETAILS");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitle.setForeground(new Color(195, 215, 240));
        subtitle.setBounds(43, 65, 400, 25);
        header.add(subtitle);

        // Form fields
        addLabel("Full Name", 50, 145);
        t1 = addField(240, 145, 540);

        addLabel("Father's Name", 50, 195);
        t2 = addField(240, 195, 540);

        addLabel("Date of Birth", 50, 245);
        t3 = addField(240, 245, 540);
        t3.setToolTipText("Enter date as DD-MM-YYYY");

        addLabel("Gender", 50, 295);

        male = new JRadioButton("Male");
        female = new JRadioButton("Female");

        styleRadio(male);
        styleRadio(female);

        male.setBounds(240, 295, 100, 32);
        female.setBounds(360, 295, 120, 32);

        gendergroup = new ButtonGroup();
        gendergroup.add(male);
        gendergroup.add(female);

        add(male);
        add(female);

        addLabel("Email Address", 50, 345);
        t5 = addField(240, 345, 540);

        addLabel("Marital Status", 50, 395);

        married = new JRadioButton("Married");
        unmarried = new JRadioButton("Unmarried");
        other = new JRadioButton("Other");

        styleRadio(married);
        styleRadio(unmarried);
        styleRadio(other);

        married.setBounds(240, 395, 100, 32);
        unmarried.setBounds(350, 395, 130, 32);
        other.setBounds(490, 395, 100, 32);

        status = new ButtonGroup();
        status.add(married);
        status.add(unmarried);
        status.add(other);

        add(married);
        add(unmarried);
        add(other);

        addLabel("Address", 50, 445);
        t7 = addField(240, 445, 540);

        addLabel("City", 50, 495);
        t8 = addField(240, 495, 540);

        addLabel("State", 50, 545);
        t9 = addField(240, 545, 540);

        addLabel("PIN Code", 50, 595);
        t10 = addField(240, 595, 540);

        // Buttons
        next = new JButton("CONTINUE  →");
        next.setFont(new Font("SansSerif", Font.BOLD, 14));
        next.setBounds(470, 675, 175, 42);
        next.setBackground(new Color(15, 40, 75));
        next.setForeground(Color.WHITE);
        next.setFocusPainted(false);
        next.setCursor(new Cursor(Cursor.HAND_CURSOR));
        next.addActionListener(this);
        add(next);

        cancel = new JButton("CANCEL");
        cancel.setFont(new Font("SansSerif", Font.BOLD, 14));
        cancel.setBounds(665, 675, 115, 42);
        cancel.setBackground(new Color(225, 232, 241));
        cancel.setForeground(new Color(15, 40, 75));
        cancel.setFocusPainted(false);
        cancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancel.addActionListener(this);
        add(cancel);

        setVisible(true);
    }

    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 16));
        label.setForeground(new Color(40, 55, 75));
        label.setBounds(x, y, 180, 32);
        add(label);
    }

    private JTextField addField(int x, int y, int width) {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setBounds(x, y, width, 34);
        field.setBackground(Color.WHITE);
        field.setForeground(new Color(35, 45, 60));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(200, 211, 225)
            ),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        add(field);
        return field;
    }

    private void styleRadio(JRadioButton radio) {
        radio.setFont(new Font("SansSerif", Font.PLAIN, 14));
        radio.setBackground(new Color(245, 248, 252));
        radio.setFocusPainted(false);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == cancel) {
            dispose();
            new Login();
            return;
        }

        if (ae.getSource() != next) {
            return;
        }

        String name = t1.getText().trim();
        String fathername = t2.getText().trim();
        String dob = t3.getText().trim();
        String emailid = t5.getText().trim();
        String address = t7.getText().trim();
        String city = t8.getText().trim();
        String stateName = t9.getText().trim();
        String pincode = t10.getText().trim();

        // Required fields
        if (name.isEmpty() || fathername.isEmpty()
                || dob.isEmpty() || emailid.isEmpty()
                || address.isEmpty() || city.isEmpty()
                || stateName.isEmpty() || pincode.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Please fill in all personal details.",
                "Missing Information",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!male.isSelected() && !female.isSelected()) {
            JOptionPane.showMessageDialog(
                this, "Please select your gender."
            );
            return;
        }

        if (!married.isSelected()
                && !unmarried.isSelected()
                && !other.isSelected()) {
            JOptionPane.showMessageDialog(
                this, "Please select your marital status."
            );
            return;
        }

        if (!emailid.matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(
                this, "Please enter a valid email address."
            );
            return;
        }

        if (!pincode.matches("[0-9]{6}")) {
            JOptionPane.showMessageDialog(
                this, "Please enter a valid 6-digit PIN code."
            );
            return;
        }

        // Save the eight fields used by your original table insert.
        String query = "INSERT INTO signup1 "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            conn db = new conn();

            if (db.c == null || db.c.isClosed()) {
                JOptionPane.showMessageDialog(
                    this, "Database connection is unavailable."
                );
                return;
            }

            try (PreparedStatement ps =
                    db.c.prepareStatement(query)) {

                ps.setString(1, name);
                ps.setString(2, fathername);
                ps.setString(3, dob);
                ps.setString(4, emailid);
                ps.setString(5, address);
                ps.setString(6, city);
                ps.setString(7, stateName);
                ps.setString(8, pincode);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Personal details saved successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    dispose();
                    new signup2();
                } else {
                    JOptionPane.showMessageDialog(
                        this, "Unable to save personal details."
                    );
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                this,
                "Database error: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new signup1());
    }
}