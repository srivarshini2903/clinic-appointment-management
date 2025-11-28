import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

public class PatientSignUpPage extends JFrame {
    public PatientSignUpPage() {
        setTitle("Patient Sign Up");
        setSize(500, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(new Color(204, 231, 255));

        JLabel title = new JLabel("PATIENT SIGN UP");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(new Color(33, 33, 33));
        title.setBounds(140, 30, 250, 30);
        add(title);

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBounds(75, 90, 350, 400);
        panel.setLayout(null);
        add(panel);

        JLabel userLabel = new JLabel("Choose Username:");
        userLabel.setBounds(30, 30, 150, 25);
        panel.add(userLabel);

        JTextField userText = new JTextField();
        userText.setBounds(30, 55, 280, 30);
        panel.add(userText);

        JLabel passwordLabel = new JLabel("Choose Password:");
        passwordLabel.setBounds(30, 95, 150, 25);
        panel.add(passwordLabel);

        JPasswordField passwordText = new JPasswordField();
        passwordText.setBounds(30, 120, 280, 30);
        panel.add(passwordText);

        JButton registerButton = new JButton("REGISTER");
        registerButton.setBounds(30, 170, 280, 40);
        registerButton.setBackground(new Color(76, 175, 80));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(registerButton);

        registerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String username = userText.getText().trim();
                String password = new String(passwordText.getPassword()).trim();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Please fill in all fields.");
                    return;
                }

                try (Connection conn = DBConnection.getConnection()) {
                    String sql = "INSERT INTO patients (pat_uname, pat_pwd) VALUES (?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, username);
                    stmt.setString(2, password);

                    stmt.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Registration successful!");
                    dispose();
                    new PatientLoginPage();
                } catch (SQLIntegrityConstraintViolationException ex) {
                    JOptionPane.showMessageDialog(null, "Username already exists. Try another.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Database error.");
                }
            }
        });

        JButton backButton = new JButton("BACK TO LOGIN");
        backButton.setBounds(30, 230, 280, 40);
        backButton.setBackground(new Color(0, 153, 255));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(backButton);

        backButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new PatientLoginPage();
            }
        });

        setVisible(true);
    }
}