package university.system.gui;

import university.system1.DBConnection;
import university.system1.UserSessionManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class FacultyStudentViewFrame extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    
    public FacultyStudentViewFrame() {
        setTitle("My Students - " + UserSessionManager.getUserName());
        setSize(800, 500);
        setLocationRelativeTo(null);
        
        String[] columns = {"Student ID", "Student Name", "Email", "Phone", "Course", "Grade"};
        tableModel = new DefaultTableModel(columns, 0);
        studentTable = new JTable(tableModel);
        
        loadMyStudents();
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        add(scrollPane);
    }
    
    private void loadMyStudents() {
        int facultyId = UserSessionManager.getUserId();
        
        try {
            String query = "SELECT s.student_id, s.name, s.email, s.phone, c.course_name, r.grade " +
                          "FROM registration r " +
                          "JOIN student s ON r.student_id = s.student_id " +
                          "JOIN course c ON r.course_id = c.course_id " +
                          "JOIN class cl ON c.course_id = cl.course_id " +
                          "WHERE cl.faculty_id = " + facultyId +
                          " ORDER BY s.name";
            
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("course_name"),
                    rs.getString("grade")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}