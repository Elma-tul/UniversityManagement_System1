/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package university.system.gui;

import university.system1.DBConnection;
import university.system1.UserSessionManager;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleCombo;
    
    public LoginFrame() {
        setTitle("University Management System - Login");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("University Management System");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 51, 102));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Login As:"), gbc);
        
        roleCombo = new JComboBox<>(new String[]{"ADMIN", "FACULTY", "STUDENT"});
        gbc.gridx = 1;
        mainPanel.add(roleCombo, gbc);
        
        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Username/ID:"), gbc);
        
        usernameField = new JTextField(15);
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);
        
        gbc.gridy = 3;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Password:"), gbc);
        
        passwordField = new JPasswordField(15);
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);
        
        JButton loginButton = new JButton("Login");
        loginButton.setBackground(new Color(0, 153, 76));
        loginButton.setForeground(Color.WHITE);
        loginButton.addActionListener(e -> login());
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> clearFields());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(loginButton);
        buttonPanel.add(clearButton);
        
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private void login() {
        String role = (String) roleCombo.getSelectedItem();
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username/ID and password!");
            return;
        }
        
        try {
            if (role.equals("ADMIN")) {
                // Check admin table
                String query = "SELECT admin_id, username FROM admin WHERE username = '" + username + 
                              "' AND password = '" + password + "'";
                ResultSet rs = DBConnection.executeQuery(query);
                
                if (rs.next()) {
                    UserSessionManager.setUser(rs.getInt("admin_id"), "ADMIN", rs.getString("username"));
                    JOptionPane.showMessageDialog(this, "Welcome Admin: " + username);
                    new DashboardFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Admin credentials!");
                }
                rs.close();
                
            } else if (role.equals("FACULTY")) {
                // Check faculty table - using email as username
                int facultyId = Integer.parseInt(username);
                String query = "SELECT faculty_id, name FROM faculty WHERE faculty_id = " + facultyId + 
                              " AND password = '" + password + "' AND status = 'active'";
                ResultSet rs = DBConnection.executeQuery(query);
                
                if (rs.next()) {
                    UserSessionManager.setUser(rs.getInt("faculty_id"), "FACULTY", rs.getString("name"));
                    JOptionPane.showMessageDialog(this, "Welcome Faculty: " + rs.getString("name"));
                    new FacultyDashboardFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Faculty credentials!\nUse Faculty ID as username");
                }
                rs.close();
                
            } else if (role.equals("STUDENT")) {
                // Check student table
                int studentId = Integer.parseInt(username);
                String query = "SELECT student_id, name FROM student WHERE student_id = " + studentId + 
                              " AND password = '" + password + "' AND status = 'active'";
                ResultSet rs = DBConnection.executeQuery(query);
                
                if (rs.next()) {
                    UserSessionManager.setUser(rs.getInt("student_id"), "STUDENT", rs.getString("name"));
                    JOptionPane.showMessageDialog(this, "Welcome Student: " + rs.getString("name"));
                    new StudentDashboardFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Student credentials!\nUse Student ID as username");
                }
                rs.close();
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Login failed: " + e.getMessage());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "For Faculty/Student, use numeric ID as username!");
        }
    }
    
    private void clearFields() {
        usernameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
    }
    
    public static void main(String[] args) {
        DBConnection.getConnection();
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}