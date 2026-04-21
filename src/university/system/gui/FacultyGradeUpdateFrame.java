package university.system.gui;

import university.system1.DBConnection;
import university.system1.UserSessionManager;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class FacultyGradeUpdateFrame extends JFrame {
    private JComboBox<String> courseCombo;
    private JComboBox<String> studentCombo;
    private JComboBox<String> gradeCombo;
    private int facultyId;
    
    public FacultyGradeUpdateFrame() {
        facultyId = UserSessionManager.getUserId();
        
        setTitle("Update Student Grades - " + UserSessionManager.getUserName());
        setSize(500, 350);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));
        
        add(new JLabel("Select Course:"));
        courseCombo = new JComboBox<>();
        loadFacultyCourses();
        courseCombo.addActionListener(e -> loadStudentsForCourse());
        add(courseCombo);
        
        add(new JLabel("Select Student:"));
        studentCombo = new JComboBox<>();
        add(studentCombo);
        
        add(new JLabel("Select Grade:"));
        gradeCombo = new JComboBox<>(new String[]{"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "D", "F"});
        add(gradeCombo);
        
        JButton updateButton = new JButton("Update Grade");
        updateButton.addActionListener(e -> updateGrade());
        add(updateButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        add(closeButton);
    }
    
    private void loadFacultyCourses() {
        try {
            // Only courses taught by this faculty
            String query = "SELECT c.course_id, c.course_name " +
                          "FROM course c " +
                          "JOIN class cl ON c.course_id = cl.course_id " +
                          "WHERE cl.faculty_id = " + facultyId;
            
            ResultSet rs = DBConnection.executeQuery(query);
            while (rs.next()) {
                courseCombo.addItem(rs.getInt("course_id") + " - " + rs.getString("course_name"));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadStudentsForCourse() {
        studentCombo.removeAllItems();
        String selected = (String) courseCombo.getSelectedItem();
        if (selected == null) return;
        
        int courseId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            String query = "SELECT s.student_id, s.name " +
                          "FROM registration r " +
                          "JOIN student s ON r.student_id = s.student_id " +
                          "WHERE r.course_id = " + courseId;
            
            ResultSet rs = DBConnection.executeQuery(query);
            while (rs.next()) {
                studentCombo.addItem(rs.getInt("student_id") + " - " + rs.getString("name"));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void updateGrade() {
        String courseSelected = (String) courseCombo.getSelectedItem();
        String studentSelected = (String) studentCombo.getSelectedItem();
        String newGrade = (String) gradeCombo.getSelectedItem();
        
        if (courseSelected == null || studentSelected == null) {
            JOptionPane.showMessageDialog(this, "Please select course and student!");
            return;
        }
        
        int courseId = Integer.parseInt(courseSelected.split(" - ")[0]);
        int studentId = Integer.parseInt(studentSelected.split(" - ")[0]);
        
        String query = String.format("UPDATE registration SET grade = '%s' WHERE student_id = %d AND course_id = %d",
                      newGrade, studentId, courseId);
        
        int result = DBConnection.executeUpdate(query);
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "Grade updated successfully to " + newGrade + "!");
        } else {
            JOptionPane.showMessageDialog(this, "Update failed!");
        }
    }
}