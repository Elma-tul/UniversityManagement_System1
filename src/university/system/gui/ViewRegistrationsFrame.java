package university.system.gui;

import university.system1.DBConnection;
import university.system1.UserSessionManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class ViewRegistrationsFrame extends JFrame {
    private JTable regTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> studentCombo;
    private boolean isAdmin;
    
    public ViewRegistrationsFrame() {
        isAdmin = UserSessionManager.isAdmin();
        
        setTitle(isAdmin ? "All Student Registrations - Admin" : "My Registrations - " + UserSessionManager.getUserName());
        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Top Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Student:"));
        studentCombo = new JComboBox<>();
        loadStudents();
        studentCombo.addActionListener(e -> loadRegistrations());
        topPanel.add(studentCombo);
        
        // If not admin, disable student selection and auto-select logged in student
        if (!isAdmin) {
            studentCombo.setEnabled(false);
            int userId = UserSessionManager.getUserId();
            for (int i = 0; i < studentCombo.getItemCount(); i++) {
                String item = studentCombo.getItemAt(i);
                if (item != null && item.startsWith(String.valueOf(userId))) {
                    studentCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        
        // Table
        String[] columns = {"Reg ID", "Student ID", "Student Name", "Course ID", "Course Name", "Grade", "Registration Date"};
        tableModel = new DefaultTableModel(columns, 0);
        regTable = new JTable(tableModel);
        regTable.setRowHeight(25);
        
        JScrollPane scrollPane = new JScrollPane(regTable);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadStudents() {
        try {
            ResultSet rs = DBConnection.executeQuery("SELECT student_id, name FROM student WHERE status = 'active' ORDER BY student_id");
            studentCombo.addItem("-- Select Student --");
            while (rs.next()) {
                studentCombo.addItem(rs.getInt("student_id") + " - " + rs.getString("name"));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadRegistrations() {
        tableModel.setRowCount(0);
        String selected = (String) studentCombo.getSelectedItem();
        
        if (selected == null || selected.equals("-- Select Student --")) {
            if (!isAdmin) {
                // Auto-select for non-admin
                return;
            }
            return;
        }
        
        int studentId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            String query = "SELECT r.registration_id, r.student_id, s.name as student_name, " +
                          "r.course_id, c.course_name, r.grade, r.registration_date " +
                          "FROM registration r " +
                          "JOIN student s ON r.student_id = s.student_id " +
                          "JOIN course c ON r.course_id = c.course_id " +
                          "WHERE r.student_id = " + studentId +
                          " ORDER BY r.registration_date DESC";
            
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("registration_id"),
                    rs.getInt("student_id"),
                    rs.getString("student_name"),
                    rs.getInt("course_id"),
                    rs.getString("course_name"),
                    rs.getString("grade"),
                    rs.getTimestamp("registration_date")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}