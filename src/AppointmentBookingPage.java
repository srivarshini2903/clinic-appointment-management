import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;

public class AppointmentBookingPage extends JFrame {
    private JLabel appointmentSummaryLabel;
    private JComboBox<String> availableSlotsComboBox;
    private JButton confirmButton;
    private static String appointmentNumber;
    private static String appointmentDate;
    private static String appointmentTime;
    private static String patientId;

    public AppointmentBookingPage() {
        setTitle("Appointment Booking");
        setSize(500, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Panel setup
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Heading
        JLabel heading = new JLabel("Confirm Your Appointment");
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setForeground(new Color(60, 60, 60));
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(heading, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;

        // Patient Summary
        appointmentSummaryLabel = new JLabel();
        appointmentSummaryLabel.setText("<html><b>Appointment Summary:</b><br>Patient Name: " + PersonalDetailsPage.fullName + "<br>Appointment Date: " + MedicalDetailsPage.appointmentDate + "<br>Preferred Time Slot: " + MedicalDetailsPage.preferredTime + "</html>");
        panel.add(appointmentSummaryLabel, gbc);

        // Available slots
        gbc.gridy++;
        panel.add(new JLabel("Available Time Slots:"), gbc);
        gbc.gridx = 1;

        availableSlotsComboBox = new JComboBox<>();
        panel.add(availableSlotsComboBox, gbc);

        // Confirm Button
        gbc.gridx = 0;
        gbc.gridy++;
        confirmButton = new JButton("Confirm Appointment");
        panel.add(confirmButton, gbc);

        add(panel);

        // Load available slots from database excluding already booked slots
        loadAvailableSlots();

        // Button Action
        confirmButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                appointmentTime = (String) availableSlotsComboBox.getSelectedItem();

                if (appointmentTime == null || appointmentTime.equals("No slots available")) {
                    JOptionPane.showMessageDialog(null, "No available time slots for the selected date.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                appointmentNumber = generateAppointmentNumber();
                appointmentDate = MedicalDetailsPage.appointmentDate;
                patientId = PersonalDetailsPage.fullName;

                // Check if selected slot is still available
                if (!isSlotAvailable(appointmentDate, appointmentTime)) {
                    JOptionPane.showMessageDialog(null, "Selected time slot is not available today. Please choose another slot.", "Slot Unavailable", JOptionPane.WARNING_MESSAGE);
                    loadAvailableSlots();
                    return;
                }

                // Proceed with booking
                Connection conn = DBConnection.getConnection();
                if (conn != null) {
                    try {
                        String sql = "INSERT INTO appointments (appointment_number, patient_name, appointment_date, appointment_time) VALUES (?, ?, ?, ?)";
                        java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                        ps.setString(1, appointmentNumber);
                        ps.setString(2, patientId);
                        ps.setDate(3, java.sql.Date.valueOf(appointmentDate));
                        ps.setString(4, appointmentTime);

                        ps.executeUpdate();
                        ps.close();
                        conn.close();

                        System.out.println("Appointment booked and inserted into database.");
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }

                JOptionPane.showMessageDialog(null,
                        "Your Appointment is Confirmed!\n\n" +
                                "Appointment Number: " + appointmentNumber + "\n" +
                                "Patient Name: " + patientId + "\n" +
                                "Date: " + appointmentDate + "\n" +
                                "Time: " + appointmentTime,
                        "Confirmation", JOptionPane.INFORMATION_MESSAGE
                );

                dispose(); // Close this window after confirmation
            }
        });

        setVisible(true);
    }

    private void loadAvailableSlots() {
        availableSlotsComboBox.removeAllItems();
        String[] allSlots = {"9-10", "10-11", "12-1", "2-3", "3-4", "4-5", "5-6"};

        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT appointment_time FROM appointments WHERE appointment_date = ?";
                java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                ps.setDate(1, java.sql.Date.valueOf(MedicalDetailsPage.appointmentDate));
                java.sql.ResultSet rs = ps.executeQuery();

                java.util.List<String> bookedSlots = new java.util.ArrayList<>();
                while (rs.next()) {
                    bookedSlots.add(rs.getString("appointment_time"));
                }
                rs.close();
                ps.close();
                conn.close();

                for (String slot : allSlots) {
                    if (!bookedSlots.contains(slot)) {
                        availableSlotsComboBox.addItem(slot);
                    }
                }

                if (availableSlotsComboBox.getItemCount() > 0) {
                    availableSlotsComboBox.setSelectedItem(MedicalDetailsPage.preferredTime);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private boolean isSlotAvailable(String date, String time) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT COUNT(*) FROM appointments WHERE appointment_date = ? AND appointment_time = ?";
                java.sql.PreparedStatement ps = conn.prepareStatement(sql);
                ps.setDate(1, java.sql.Date.valueOf(date));
                ps.setString(2, time);
                java.sql.ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    int count = rs.getInt(1);
                    rs.close();
                    ps.close();
                    conn.close();
                    return count == 0;
                }
                rs.close();
                ps.close();
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return false;
    }

    private String generateAppointmentNumber() {
        return "APT" + (int)(Math.random() * 10000);
    }

    public static void main(String[] args) {
        new AppointmentBookingPage();
    }
}
