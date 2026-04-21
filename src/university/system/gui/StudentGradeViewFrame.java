package university.system.gui;

import university.system1.DBConnection;
import university.system1.UserSessionManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class StudentGradeViewFrame extends JFrame {
    
    public StudentGradeViewFrame() {
        int studentId = UserSessionManager.getUserId();
        String studentName = UserSessionManager.getUserName();
        
        setTitle("My Grades - " + studentName);
        setSize(800, 500);
        setLocationRelativeTo(null);
        
        // REMOVED "Semester" column
        String[] columns = {"Course Name", "Credits", "Grade", "Registration Date"};
        DefaultTableModel tableModel = new DefaultTableModel(columns, 0);
        JTable gradeTable = new JTable(tableModel);
        
        try {
            // REMOVED semester from query
            String query = "SELECT c.course_name, c.credits, r.grade, r.registration_date " +
                          "FROM registration r " +
                          "JOIN course c ON r.course_id = c.course_id " +
                          "WHERE r.student_id = " + studentId +
                          " ORDER BY r.registration_date DESC";
            
            ResultSet rs = DBConnection.executeQuery(query);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("course_name"),
                    rs.getInt("credits"),
                    rs.getString("grade"),
                    rs.getTimestamp("registration_date")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
        
        JScrollPane scrollPane = new JScrollPane(gradeTable);
        add(scrollPane, BorderLayout.CENTER);
        
        JLabel summaryLabel = new JLabel("Student: " + studentName + " (ID: " + studentId + ")", JLabel.CENTER);
        summaryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        summaryLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(summaryLabel, BorderLayout.NORTH);
    }
}