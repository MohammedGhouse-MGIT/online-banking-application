package bankmanagementsystem;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class signup2 extends JFrame implements ActionListener {

    JComboBox<String> religion, box, box1, box2, box3, box4, box5;
    JTextField t1, t2;
    JButton next;

    signup2() {

        setTitle("Account Application Form - Page 2");
        setSize(850, 800);
        setLocation(350, 10);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel application = new JLabel("ACCOUNT APPLICATION FORM.");
        application.setFont(new Font("Raleway", Font.BOLD, 28));
        application.setBounds(140, 20, 600, 40);
        add(application);

        JLabel additionalDetails = new JLabel("Page 2: Additional Details");
        additionalDetails.setFont(new Font("Raleway", Font.BOLD, 22));
        additionalDetails.setBounds(250, 80, 400, 30);
        add(additionalDetails);

        JLabel religionLabel = new JLabel("Religion:");
        religionLabel.setFont(new Font("Raleway", Font.BOLD, 20));
        religionLabel.setBounds(100, 140, 200, 30);
        add(religionLabel);

        String[] religionValues = {
            "Hindu", "Muslim", "Sikh", "Christian", "Other"
        };

        religion = new JComboBox<>(religionValues);
        religion.setBounds(300, 140, 400, 30);
        religion.setBackground(Color.WHITE);
        add(religion);

        JLabel category = new JLabel("Category:");
        category.setFont(new Font("Raleway", Font.BOLD, 20));
        category.setBounds(100, 190, 200, 30);
        add(category);

        String[] categoryValues = {
            "General", "OBC", "SC", "ST", "Minority"
        };

        box = new JComboBox<>(categoryValues);
        box.setBounds(300, 190, 400, 30);
        box.setBackground(Color.WHITE);
        add(box);

        JLabel income = new JLabel("Income:");
        income.setFont(new Font("Raleway", Font.BOLD, 20));
        income.setBounds(100, 240, 200, 30);
        add(income);

        String[] incomeValues = {
            "Null", "Below 1,50,000", "Below 2,50,000",
            "Below 5,00,000", "Above 5,00,000"
        };

        box1 = new JComboBox<>(incomeValues);
        box1.setBounds(300, 240, 400, 30);
        box1.setBackground(Color.WHITE);
        add(box1);

        JLabel education = new JLabel("Educational Details:");
        education.setFont(new Font("Raleway", Font.BOLD, 20));
        education.setBounds(100, 280, 250, 30);
        add(education);

        JLabel qualification = new JLabel("Qualification:");
        qualification.setFont(new Font("Raleway", Font.BOLD, 20));
        qualification.setBounds(100, 320, 200, 30);
        add(qualification);

        String[] educationValues = {
            "Non Graduate", "Graduate", "Post Graduate",
            "Doctorate", "Others"
        };

        box2 = new JComboBox<>(educationValues);
        box2.setBounds(300, 320, 400, 30);
        box2.setBackground(Color.WHITE);
        add(box2);

        JLabel occupation = new JLabel("Occupation:");
        occupation.setFont(new Font("Raleway", Font.BOLD, 20));
        occupation.setBounds(100, 390, 200, 30);
        add(occupation);

        String[] occupationValues = {
            "Salaried", "Self-Employed", "Business",
            "Student", "Other"
        };

        box3 = new JComboBox<>(occupationValues);
        box3.setBounds(300, 390, 400, 30);
        box3.setBackground(Color.WHITE);
        add(box3);

        JLabel panno = new JLabel("PAN No:");
        panno.setFont(new Font("Raleway", Font.BOLD, 20));
        panno.setBounds(100, 440, 200, 30);
        add(panno);

        t1 = new JTextField();
        t1.setFont(new Font("Raleway", Font.BOLD, 14));
        t1.setBounds(300, 440, 400, 30);
        add(t1);

        JLabel aadhar = new JLabel("Aadhaar No:");
        aadhar.setFont(new Font("Raleway", Font.BOLD, 20));
        aadhar.setBounds(100, 490, 200, 30);
        add(aadhar);

        t2 = new JTextField();
        t2.setFont(new Font("Raleway", Font.BOLD, 14));
        t2.setBounds(300, 490, 400, 30);
        add(t2);

        JLabel citizen = new JLabel("Are you a senior citizen?");
        citizen.setFont(new Font("Raleway", Font.BOLD, 20));
        citizen.setBounds(100, 540, 300, 30);
        add(citizen);

        String[] seniorValues = {"Yes", "No"};

        box4 = new JComboBox<>(seniorValues);
        box4.setBounds(400, 540, 100, 30);
        box4.setBackground(Color.WHITE);
        add(box4);

        JLabel existing = new JLabel("Do you have an existing account?");
        existing.setFont(new Font("Raleway", Font.BOLD, 18));
        existing.setBounds(100, 590, 320, 30);
        add(existing);

        String[] existingValues = {"Yes", "No"};

        box5 = new JComboBox<>(existingValues);
        box5.setBounds(430, 590, 100, 30);
        box5.setBackground(Color.WHITE);
        add(box5);

        next = new JButton("NEXT");
        next.setFont(new Font("Raleway", Font.BOLD, 14));
        next.setBounds(620, 660, 80, 30);
        next.setBackground(Color.BLACK);
        next.setForeground(Color.WHITE);
        next.addActionListener(this);
        add(next);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {

        // Get selected values from combo boxes
        String sreligion = (String) religion.getSelectedItem();
        String scategory = (String) box.getSelectedItem();
        String sincome = (String) box1.getSelectedItem();
        String qualification = (String) box2.getSelectedItem();
        String soccupation = (String) box3.getSelectedItem();
        String span = t1.getText().trim();
        String saadhaar = t2.getText().trim();
        String senior = (String) box4.getSelectedItem();
        String existing = (String) box5.getSelectedItem();

        // Check that the selected values are not null
        if (sreligion == null || scategory == null
                || sincome == null || qualification == null
                || soccupation == null || senior == null
                || existing == null) {

            JOptionPane.showMessageDialog(
                this,
                "Please select all required options."
            );
            return;
        }

        Connection connection = null;

        try {
            // Use your existing database connection class
            conn c = new conn();
            connection = c.c;

            if (connection == null || connection.isClosed()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Database connection is not available."
                );
                return;
            }

            String query = "INSERT INTO signup2 "
                    + "(religion, category, income, education, occupation, "
                    + "pan, aadhar, seniorcitizen, existingaccount) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps =
                    connection.prepareStatement(query)) {

                ps.setString(1, sreligion);
               ps.setString(2, scategory);
                ps.setString(3, sincome);
                ps.setString(4, qualification);
                ps.setString(5, soccupation);
                ps.setString(6, span);
                ps.setString(7, saadhaar);
                ps.setString(8, senior);
                ps.setString(9, existing);

                ps.executeUpdate();
                setVisible(true);
                new signup3().setVisible(true);
            }

            JOptionPane.showMessageDialog(
                this,
                "Details saved successfully!"
            );

           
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
        new signup2();
    }
}
