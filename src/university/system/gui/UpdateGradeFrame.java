package university.system.gui;

import university.system1.DBConnection;
import university.system1.UserSessionManager;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UpdateGradeFrame extends JFrame {
    private JComboBox<String> courseCombo;
    private JComboBox<String> studentCombo;
    private JComboBox<String> gradeCombo;
    
    public UpdateGradeFrame() {
        setTitle("Update Student Grades - " + UserSessionManager.getUserName());
        setSize(550, 350);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 2, 10, 10));
        
        add(new JLabel("Select Course:"));
        courseCombo = new JComboBox<>();
        loadCourses();
        courseCombo.addActionListener(e -> loadStudentsForCourse());
        add(courseCombo);
        
        add(new JLabel("Select Student:"));
        studentCombo = new JComboBox<>();
        add(studentCombo);
        
        add(new JLabel("Select Grade:"));
        gradeCombo = new JComboBox<>(new String[]{"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "D", "F", "Pending"});
        add(gradeCombo);
        
        JButton updateButton = new JButton("Update Grade");
        updateButton.addActionListener(e -> updateGrade());
        add(updateButton);
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            loadCourses();
            loadStudentsForCourse();
        });
        add(refreshButton);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        add(closeButton);
        
        // Show role info
        JLabel roleLabel = new JLabel("Role: " + UserSessionManager.getUserType() + 
            " - " + (UserSessionManager.isAdmin() ? "Can update any course" : "Can only update assigned courses"));
        roleLabel.setFont(new Font("Arial", Font.ITALIC, 10));
        roleLabel.setForeground(Color.BLUE);
        add(roleLabel);
        add(new JLabel("")); // Empty cell for layout
    }
    
    private void loadCourses() {
        courseCombo.removeAllItems();
        try {
            String query;
            
            if (UserSessionManager.isAdmin()) {
                // Admin sees ALL courses
                query = "SELECT course_id, course_name FROM course ORDER BY course_id";
            } else {
                // Faculty sees only their assigned courses
                int facultyId = UserSessionManager.getUserId();
                query = "SELECT DISTINCT c.course_id, c.course_name " +
                       "FROM course c " +
                       "JOIN class cl ON c.course_id = cl.course_id " +
                       "WHERE cl.faculty_id = " + facultyId +
                       " ORDER BY c.course_id";
            }
            
            ResultSet rs = DBConnection.executeQuery(query);
            boolean hasCourses = false;
            while (rs.next()) {
                hasCourses = true;
                courseCombo.addItem(rs.getInt("course_id") + " - " + rs.getString("course_name"));
            }
            rs.close();
            
            if (!hasCourses) {
                courseCombo.addItem("No courses available");
                courseCombo.setEnabled(false);
            } else {
                courseCombo.setEnabled(true);
                if (courseCombo.getItemCount() > 0) {
                    loadStudentsForCourse(); // Load students for first course
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage());
        }
    }
    
    private void loadStudentsForCourse() {
        studentCombo.removeAllItems();
        String selected = (String) courseCombo.getSelectedItem();
        if (selected == null || selected.equals("No courses available")) return;
        
        int courseId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            String query;
            
            if (UserSessionManager.isAdmin()) {
                // Admin sees ALL students with registration status
                query = "SELECT s.student_id, s.name, " +
                       "COALESCE(r.grade, 'Not Registered') as current_grade " +
                       "FROM student s " +
                       "LEFT JOIN registration r ON s.student_id = r.student_id AND r.course_id = " + courseId + " " +
                       "ORDER BY s.student_id";
            } else {
                // Faculty sees only students registered for their course
                query = "SELECT s.student_id, s.name, " +
                       "COALESCE(r.grade, 'No Grade') as current_grade " +
                       "FROM registration r " +
                       "JOIN student s ON r.student_id = s.student_id " +
                       "WHERE r.course_id = " + courseId +
                       " ORDER BY s.student_id";
            }
            
            ResultSet rs = DBConnection.executeQuery(query);
            boolean hasStudents = false;
            while (rs.next()) {
                hasStudents = true;
                String currentGrade = rs.getString("current_grade");
                studentCombo.addItem(rs.getInt("student_id") + " - " + rs.getString("name") + 
                                    " [Current: " + currentGrade + "]");
            }
            rs.close();
            
            if (!hasStudents) {
                if (UserSessionManager.isAdmin()) {
                    studentCombo.addItem("No students found in system");
                } else {
                    studentCombo.addItem("No students registered for this course");
                }
                studentCombo.setEnabled(false);
            } else {
                studentCombo.setEnabled(true);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading students: " + e.getMessage());
        }
    }
    
    private void updateGrade() {
        String courseSelected = (String) courseCombo.getSelectedItem();
        String studentSelected = (String) studentCombo.getSelectedItem();
        String newGrade = (String) gradeCombo.getSelectedItem();
        
        if (courseSelected == null || studentSelected == null || 
            courseSelected.equals("No courses available") ||
            studentSelected.equals("No students found in system") || 
            studentSelected.equals("No students registered for this course")) {
            JOptionPane.showMessageDialog(this, "Please select valid course and student!");
            return;
        }
        
        int courseId = Integer.parseInt(courseSelected.split(" - ")[0]);
        int studentId = Integer.parseInt(studentSelected.split(" - ")[0]);
        
        try {
            // Check if registration exists
            String checkQuery = "SELECT COUNT(*) FROM registration WHERE student_id = " + studentId + 
                               " AND course_id = " + courseId;
            ResultSet rs = DBConnection.executeQuery(checkQuery);
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            
            // Handle unregistered students (Admin only)
            if (count == 0) {
                if (UserSessionManager.isAdmin()) {
                    int response = JOptionPane.showConfirmDialog(this, 
                        "Student is not registered for this course.\nDo you want to register them and assign this grade?",
                        "Register Student", JOptionPane.YES_NO_OPTION);
                    if (response == JOptionPane.YES_OPTION) {
                        String insertQuery = "INSERT INTO registration (student_id, course_id, grade) VALUES (" +
                                            studentId + ", " + courseId + ", '" + newGrade + "')";
                        int result = DBConnection.executeUpdate(insertQuery);
                        if (result > 0) {
                            JOptionPane.showMessageDialog(this, "Student registered and grade set to " + newGrade + "!");
                            loadStudentsForCourse(); // Refresh the list
                        } else {
                            JOptionPane.showMessageDialog(this, "Registration failed!");
                        }
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Student is not registered for this course!");
                }
                return;
            }
            
            // Update existing grade
            String updateQuery = "UPDATE registration SET grade = '" + newGrade + 
                                "' WHERE student_id = " + studentId + " AND course_id = " + courseId;
            
            int result = DBConnection.executeUpdate(updateQuery);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Grade updated successfully to " + newGrade + "!");
                loadStudentsForCourse(); // Refresh the student list
            } else {
                JOptionPane.showMessageDialog(this, "Update failed!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating grade: " + e.getMessage());
        }
    }
}