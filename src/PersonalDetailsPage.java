import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;

public class PersonalDetailsPage extends JFrame {
    private JTextField nameField, ageField, dobField, phoneField, emailField;
    private JTextArea addressArea;
    private JComboBox<String> genderBox;
    private JButton saveButton, editButton, nextButton;
    private boolean isSaved = false;

    public static String fullName, gender, age, dob, phone, email, address; // Static to pass to next page

    public PersonalDetailsPage() {
        setTitle("Personal Details");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Main Panel
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel heading = new JLabel("Enter Personal Details");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(60, 60, 60));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(heading, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        nameField = new JTextField(20);
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 1;
        genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        panel.add(genderBox, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1;
        ageField = new JTextField(20);
        panel.add(ageField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Date of Birth (yyyy-mm-dd):"), gbc);
        gbc.gridx = 1;
        dobField = new JTextField(20);
        panel.add(dobField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Phone Number:"), gbc);
        gbc.gridx = 1;
        phoneField = new JTextField(20);
        panel.add(phoneField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Email Address:"), gbc);
        gbc.gridx = 1;
        emailField = new JTextField(20);
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        addressArea = new JTextArea(3, 20);
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(addressArea), gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        saveButton = new JButton("Save");
        editButton = new JButton("Edit");
        editButton.setEnabled(false);
        panel.add(saveButton, gbc);
        gbc.gridx = 1;
        panel.add(editButton, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        nextButton = new JButton("Next");
        nextButton.setEnabled(false);
        panel.add(nextButton, gbc);

        add(panel);

        // Button actions
      saveButton.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        if (validateFields()) {
            fullName = nameField.getText();
            gender = (String) genderBox.getSelectedItem();
            age = ageField.getText();
            dob = dobField.getText();
            phone = phoneField.getText();
            email = emailField.getText();
            address = addressArea.getText();

            isSaved = true;
            saveButton.setEnabled(false);
            editButton.setEnabled(true);
            nextButton.setEnabled(true);

            // 👉 Insert into database here
            Connection conn = DBConnection.getConnection();
            if (conn == null) {
                System.out.println("Failed to establish database connection.");
            } else {
                try {
                    conn.setAutoCommit(false); // Disable auto-commit for transaction control
                    System.out.println("Inserting personal details: " + fullName + ", " + gender + ", " + age + ", " + dob + ", " + phone + ", " + email + ", " + address);
                    String sql = "INSERT INTO personal_details (full_name, gender, age, dob, phone, email, address) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, fullName);
                    ps.setString(2, gender);
                    ps.setInt(3, Integer.parseInt(age));
                    ps.setDate(4, java.sql.Date.valueOf(dob));
                    ps.setString(5, phone);
                    ps.setString(6, email);
                    ps.setString(7, address);
                    
                    int rows = ps.executeUpdate();
                    conn.commit(); // Commit the transaction
                    System.out.println("Rows inserted: " + rows);
                    ps.close();
                    conn.close();
                    
                    System.out.println("Personal details inserted into database.");
                } catch (java.sql.SQLException ex) {
                    System.out.println("SQL Exception during personal details insert:");
                    System.out.println("SQLState: " + ex.getSQLState());
                    System.out.println("ErrorCode: " + ex.getErrorCode());
                    System.out.println("Message: " + ex.getMessage());
                    ex.printStackTrace();
                    try {
                        if (conn != null) {
                            conn.rollback();
                            System.out.println("Transaction rolled back.");
                        }
                    } catch (java.sql.SQLException rollbackEx) {
                        System.out.println("Error during rollback:");
                        rollbackEx.printStackTrace();
                    }
                } catch (Exception ex) {
                    System.out.println("Exception during personal details insert:");
                    ex.printStackTrace();
                }
            }

            JOptionPane.showMessageDialog(null, "Details Saved Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            setFieldsEditable(false);
        }
    }
});

        editButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                isSaved = false;
                saveButton.setEnabled(true);
                editButton.setEnabled(false);
                nextButton.setEnabled(false);
                setFieldsEditable(true);
            }
        });

        nextButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (isSaved) {
                    new MedicalDetailsPage();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(null, "Please save the details before proceeding.", "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        setVisible(true);
    }

    private void setFieldsEditable(boolean editable) {
        nameField.setEditable(editable);
        genderBox.setEnabled(editable);
        ageField.setEditable(editable);
        dobField.setEditable(editable);
        phoneField.setEditable(editable);
        emailField.setEditable(editable);
        addressArea.setEditable(editable);
    }

    private boolean validateFields() {
        if (nameField.getText().trim().isEmpty() || ageField.getText().trim().isEmpty() || dobField.getText().trim().isEmpty() ||
                phoneField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty() || addressArea.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        try {
            Integer.parseInt(ageField.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age must be a number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!phoneField.getText().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be 10 digits!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!emailField.getText().contains("@")) {
            JOptionPane.showMessageDialog(this, "Invalid email address!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    public static void main(String[] args) {
        new PersonalDetailsPage();
    }
}