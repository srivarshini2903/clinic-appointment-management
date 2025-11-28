import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

public class PatientLoginPage extends JFrame {
    public PatientLoginPage() {
        setTitle("Patient Login");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(204, 231, 255));

        JLabel title = new JLabel("PATIENT LOGIN");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(33, 33, 33));
        title.setBounds(150, 30, 250, 30);
        add(title);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBounds(75, 90, 350, 400);
        panel.setLayout(null);
        add(panel);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(30, 30, 80, 25);
        panel.add(userLabel);

        JTextField userText = new JTextField();
        userText.setBounds(30, 55, 280, 30);
        panel.add(userText);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(30, 95, 80, 25);
        panel.add(passwordLabel);

        JPasswordField passwordText = new JPasswordField();
        passwordText.setBounds(30, 120, 280, 30);
        panel.add(passwordText);

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBounds(30, 170, 280, 40);
        loginButton.setBackground(new Color(76, 175, 80));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(loginButton);

        loginButton.addActionListener(e -> {
            String username = userText.getText();
            String password = new String(passwordText.getPassword());

            try (Connection conn = DBConnection.getConnection()) {
                String sql = "SELECT * FROM patients WHERE pat_uname = ? AND pat_pwd = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    JOptionPane.showMessageDialog(null, "Login successful!");
                    dispose();
                    new PersonalDetailsPage();
                } else {
                    JOptionPane.showMessageDialog(null, "Wrong username or password. Try again.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Database error.");
            }
        });

        JButton signUpButton = new JButton("SIGN UP");
        signUpButton.setBounds(30, 220, 280, 40);
        signUpButton.setBackground(new Color(76, 175, 80));
        signUpButton.setForeground(Color.WHITE);
        signUpButton.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(signUpButton);

        signUpButton.addActionListener(e -> {
            dispose();
            new PatientSignUpPage();
        });

        JButton continueAsDoctor = new JButton("CONTINUE AS DOCTOR");
        continueAsDoctor.setBounds(30, 280, 280, 40);
        continueAsDoctor.setBackground(new Color(0, 153, 255));
        continueAsDoctor.setForeground(Color.WHITE);
        continueAsDoctor.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(continueAsDoctor);

        continueAsDoctor.addActionListener(e -> {
            dispose();
            new DoctorLoginPage();
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new PatientLoginPage();
    }
}