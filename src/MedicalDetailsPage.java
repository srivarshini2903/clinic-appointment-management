import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;

public class MedicalDetailsPage extends JFrame {
    private JTextField bloodGroupField, reasonField, allergiesField, conditionsField, appointmentDateField;
    private JComboBox<String> preferredTimeBox;
    private JButton saveButton, editButton, nextButton;
    private boolean isSaved = false;

    public static String bloodGroup, reasonForVisit, allergies, existingConditions, preferredTime, appointmentDate;

    public MedicalDetailsPage() {
        setTitle("Medical Details");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Main Panel
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel heading = new JLabel("Enter Medical Details");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(60, 60, 60));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(heading, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        panel.add(new JLabel("Blood Group:"), gbc);
        gbc.gridx = 1;
        bloodGroupField = new JTextField(20);
        panel.add(bloodGroupField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Reason for Visit:"), gbc);
        gbc.gridx = 1;
        reasonField = new JTextField(20);
        panel.add(reasonField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Known Allergies:"), gbc);
        gbc.gridx = 1;
        allergiesField = new JTextField(20);
        panel.add(allergiesField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Existing Medical Conditions:"), gbc);
        gbc.gridx = 1;
        conditionsField = new JTextField(20);
        panel.add(conditionsField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Preferred Appointment Date (yyyy-mm-dd):"), gbc);
        gbc.gridx = 1;
        appointmentDateField = new JTextField(20);
        panel.add(appointmentDateField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Preferred Time Slot:"), gbc);
        gbc.gridx = 1;
        preferredTimeBox = new JComboBox<>(new String[]{"9-10", "10-11", "12-1", "2-3", "3-4", "4-5", "5-6"});
        panel.add(preferredTimeBox, gbc);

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
            bloodGroup = bloodGroupField.getText();
            reasonForVisit = reasonField.getText();
            allergies = allergiesField.getText();
            existingConditions = conditionsField.getText();
            preferredTime = (String) preferredTimeBox.getSelectedItem();
            appointmentDate = appointmentDateField.getText();

            isSaved = true;
            saveButton.setEnabled(false);
            editButton.setEnabled(true);
            nextButton.setEnabled(true);

            // 👉 INSERT INTO DATABASE HERE
            Connection conn = DBConnection.getConnection();
            if (conn != null) {
                try {
                    System.out.println("Inserting medical details with values:");
                    System.out.println("Blood Group: " + bloodGroup);
                    System.out.println("Reason for Visit: " + reasonForVisit);
                    System.out.println("Allergies: " + allergies);
                    System.out.println("Existing Conditions: " + existingConditions);
                    System.out.println("Preferred Time: " + preferredTime);
                    System.out.println("Appointment Date: " + appointmentDate);

                    String sql = "INSERT INTO medical_details (full_name, blood_group, reason_for_visit, allergies, existing_conditions, preferred_time_slot, appointment_date) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                    ps.setString(1, PersonalDetailsPage.fullName);
                    ps.setString(2, bloodGroup);
                    ps.setString(3, reasonForVisit);
                    ps.setString(4, allergies);
                    ps.setString(5, existingConditions);
                    ps.setString(6, preferredTime);
                    ps.setDate(7, java.sql.Date.valueOf(appointmentDate));

                    int rowsInserted = ps.executeUpdate();
                    System.out.println("Rows inserted: " + rowsInserted);

                    ps.close();
                    conn.close();

                    System.out.println("Medical details inserted into database.");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            JOptionPane.showMessageDialog(null, "Medical Details Saved Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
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
                    new AppointmentBookingPage();
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(null, "Please save the details before proceeding.", "Warning", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        setVisible(true);
    }

    private void setFieldsEditable(boolean editable) {
        bloodGroupField.setEditable(editable);
        reasonField.setEditable(editable);
        allergiesField.setEditable(editable);
        conditionsField.setEditable(editable);
        appointmentDateField.setEditable(editable);
        preferredTimeBox.setEnabled(editable);
    }

    private boolean validateFields() {
        if (bloodGroupField.getText().trim().isEmpty() || reasonField.getText().trim().isEmpty() ||
                appointmentDateField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all mandatory fields!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        if (!appointmentDateField.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Please enter yyyy-mm-dd.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        return true;
    }

    public static void main(String[] args) {
        new MedicalDetailsPage();
    }
}