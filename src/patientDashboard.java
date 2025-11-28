import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.Vector;

public class patientDashboard extends JFrame {
    private DefaultListModel<String> patientListModel;
    private JList<String> patientList;
    private JTable todayTable, upcomingTable;
    private DefaultTableModel todayModel, upcomingModel;
    private JLabel phoneLabel, bloodTypeLabel, allergiesLabel, lastVisitLabel;

    public patientDashboard() {
        setTitle("Patient Dashboard");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // LEFT PANEL -> Patient List
        patientListModel = new DefaultListModel<>();
        patientList = new JList<>(patientListModel);
        patientList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(patientList);
        listScrollPane.setBorder(BorderFactory.createTitledBorder("Patients"));

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(listScrollPane, BorderLayout.CENTER);

        // RIGHT PANEL -> Patient Details + Appointments
        JPanel rightPanel = new JPanel(new BorderLayout());

        // Top Part - Patient Details
        JPanel detailsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        detailsPanel.setBorder(BorderFactory.createTitledBorder("Patient Info"));

        phoneLabel = new JLabel("Phone: ");
        bloodTypeLabel = new JLabel("Blood Group: ");
        allergiesLabel = new JLabel("Allergies: ");
        lastVisitLabel = new JLabel("Last Visit: ");

        detailsPanel.add(phoneLabel);
        detailsPanel.add(bloodTypeLabel);
        detailsPanel.add(allergiesLabel);
        detailsPanel.add(lastVisitLabel);

        // Bottom Part - Tabs (Today, Upcoming)
        JTabbedPane tabbedPane = new JTabbedPane();
        String[] columns = {"Patient Name", "Appointment Date", "Appointment Time", "Reason for Visit"};

        todayModel = new DefaultTableModel(columns, 0);
        upcomingModel = new DefaultTableModel(columns, 0);

        todayTable = new JTable(todayModel);
        upcomingTable = new JTable(upcomingModel);

        tabbedPane.addTab("Today's Appointments", new JScrollPane(todayTable));
        tabbedPane.addTab("Upcoming Appointments", new JScrollPane(upcomingTable));

        // Assemble Right Panel
        rightPanel.add(detailsPanel, BorderLayout.NORTH);
        rightPanel.add(tabbedPane, BorderLayout.CENTER);

        // Split into Left and Right Panels
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(250);
        add(splitPane, BorderLayout.CENTER);

        // Load appointment data and fill patient list
        loadAppointments();

        // Mouse listener for double-click in tables
        MouseAdapter mouseAdapter = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                JTable target = (JTable) e.getSource();
                if (e.getClickCount() == 2 && target.getSelectedRow() != -1) {
                    int row = target.getSelectedRow();
                    String patientName = (String) target.getValueAt(row, 0);
                    String appointmentDate = (String) target.getValueAt(row, 1);
                    showPatientDetails(patientName, appointmentDate);
                }
            }
        };

        todayTable.addMouseListener(mouseAdapter);
        upcomingTable.addMouseListener(mouseAdapter);

        // List selection listener for patient list (future if you want)
        patientList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedPatient = patientList.getSelectedValue();
                if (selectedPatient != null) {
                    // Optional: Load patient basic info
                    loadPatientBasicInfo(selectedPatient);
                }
            }
        });

        setVisible(true);
    }

    private void loadAppointments() {
        todayModel.setRowCount(0);
        upcomingModel.setRowCount(0);
        patientListModel.clear();

        LocalDate today = LocalDate.now();

        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT a.patient_name, a.appointment_date, a.appointment_time, m.reason_for_visit " +
                             "FROM appointments a " +
                             "LEFT JOIN medical_details m ON a.patient_name = m.full_name " +
                             "WHERE a.appointment_date >= ? " +
                             "ORDER BY a.appointment_date, a.appointment_time";

                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setDate(1, java.sql.Date.valueOf(today));
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    String patientName = rs.getString("patient_name");
                    Date appointmentDate = rs.getDate("appointment_date");
                    String appointmentTime = rs.getString("appointment_time");
                    String reason = rs.getString("reason_for_visit");

                    Vector<String> row = new Vector<>();
                    row.add(patientName);
                    row.add(appointmentDate.toString());
                    row.add(appointmentTime);
                    row.add(reason != null ? reason : "");

                    if (appointmentDate.toLocalDate().isEqual(today)) {
                        todayModel.addRow(row);
                    } else {
                        upcomingModel.addRow(row);
                    }

                    // Add to patient list if not already present
                    if (!patientListModel.contains(patientName)) {
                        patientListModel.addElement(patientName);
                    }
                }

                rs.close();
                ps.close();
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error loading appointments: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showPatientDetails(String patientName, String appointmentDate) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT p.full_name, p.gender, p.age, p.dob, p.phone, p.email, p.address, " +
                             "m.blood_group, m.reason_for_visit, m.allergies, m.existing_conditions, m.preferred_time_slot, m.appointment_date " +
                             "FROM personal_details p " +
                             "LEFT JOIN medical_details m ON p.full_name = m.full_name AND m.appointment_date = ? " +
                             "WHERE p.full_name = ?";

                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setDate(1, java.sql.Date.valueOf(appointmentDate));
                ps.setString(2, patientName);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    StringBuilder details = new StringBuilder();
                    details.append("Full Name: ").append(rs.getString("full_name")).append("\n");
                    details.append("Gender: ").append(rs.getString("gender")).append("\n");
                    details.append("Age: ").append(rs.getInt("age")).append("\n");
                    details.append("Date of Birth: ").append(rs.getDate("dob")).append("\n");
                    details.append("Phone: ").append(rs.getString("phone")).append("\n");
                    details.append("Email: ").append(rs.getString("email")).append("\n");
                    details.append("Address: ").append(rs.getString("address")).append("\n\n");

                    details.append("Blood Group: ").append(rs.getString("blood_group")).append("\n");
                    details.append("Reason for Visit: ").append(rs.getString("reason_for_visit")).append("\n");
                    details.append("Allergies: ").append(rs.getString("allergies")).append("\n");
                    details.append("Existing Conditions: ").append(rs.getString("existing_conditions")).append("\n");
                    details.append("Preferred Time Slot: ").append(rs.getString("preferred_time_slot")).append("\n");
                    details.append("Appointment Date: ").append(rs.getDate("appointment_date")).append("\n");

                    JOptionPane.showMessageDialog(this, details.toString(), "Patient Details", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "No details found for the selected patient and appointment date.", "No Details", JOptionPane.INFORMATION_MESSAGE);
                }

                rs.close();
                ps.close();
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error fetching patient details: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Optional: show phone/blood group/allergies/last visit on selecting patient
    private void loadPatientBasicInfo(String patientName) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                String sql = "SELECT p.phone, m.blood_group, m.allergies, MAX(a.appointment_date) AS last_visit " +
                             "FROM personal_details p " +
                             "LEFT JOIN medical_details m ON p.full_name = m.full_name " +
                             "LEFT JOIN appointments a ON p.full_name = a.patient_name " +
                             "WHERE p.full_name = ? " +
                             "GROUP BY p.phone, m.blood_group, m.allergies";

                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, patientName);
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    String phone = rs.getString("phone");
                    String bloodGroup = rs.getString("blood_group");
                    String allergies = rs.getString("allergies");
                    Date lastVisitDate = rs.getDate("last_visit");

                    phoneLabel.setText("Phone: " + (phone != null ? phone : "N/A"));
                    bloodTypeLabel.setText("Blood Group: " + (bloodGroup != null ? bloodGroup : "N/A"));
                    allergiesLabel.setText("Allergies: " + (allergies != null ? allergies : "N/A"));
                    lastVisitLabel.setText("Last Visit: " + (lastVisitDate != null ? lastVisitDate.toString() : "N/A"));
                } else {
                    phoneLabel.setText("Phone: N/A");
                    bloodTypeLabel.setText("Blood Group: N/A");
                    allergiesLabel.setText("Allergies: N/A");
                    lastVisitLabel.setText("Last Visit: N/A");
                }

                rs.close();
                ps.close();
                conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error loading patient info: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        new patientDashboard();
    }
}
