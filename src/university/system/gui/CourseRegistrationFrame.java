package university.system.gui;

import university.system1.DBConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class CourseRegistrationFrame extends JFrame {
    private JComboBox<String> studentCombo;
    private JTable courseTable;
    private DefaultTableModel tableModel;
    
    public CourseRegistrationFrame() {
        setTitle("Course Registration - Admin Panel");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Top Panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Registration Information"));
        
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectionPanel.add(new JLabel("Select Student:"));
        studentCombo = new JComboBox<>();
        studentCombo.setPreferredSize(new Dimension(250, 30));
        loadStudents();
        selectionPanel.add(studentCombo);
        
        JButton registerButton = new JButton("REGISTER SELECTED COURSES");
        registerButton.setBackground(new Color(0, 102, 204));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 14));
        registerButton.setPreferredSize(new Dimension(250, 40));
        registerButton.addActionListener(e -> registerCourse());
        
        topPanel.add(selectionPanel, BorderLayout.WEST);
        topPanel.add(registerButton, BorderLayout.EAST);
        
        // Course Table
        String[] columns = {"Select", "Course ID", "Course Name", "Credits", "Department"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? Boolean.class : String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };
        
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(30);
        loadCourses();
        
        JScrollPane scrollPane = new JScrollPane(courseTable);
        
        // Bottom Instruction
        JLabel instructionLabel = new JLabel("  ✓ Select a student, check courses, then click 'REGISTER SELECTED COURSES'");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        instructionLabel.setForeground(new Color(0, 102, 51));
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(instructionLabel, BorderLayout.SOUTH);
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
    
    private void loadCourses() {
        tableModel.setRowCount(0);
        try {
            String query = "SELECT c.course_id, c.course_name, c.credits, d.department_name " +
                          "FROM course c LEFT JOIN department d ON c.department_id = d.department_id " +
                          "ORDER BY c.course_id";
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    false,
                    rs.getInt("course_id"),
                    rs.getString("course_name"),
                    rs.getInt("credits"),
                    rs.getString("department_name")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void registerCourse() {
        String studentSelected = (String) studentCombo.getSelectedItem();
        
        if (studentSelected == null || studentSelected.equals("-- Select Student --")) {
            JOptionPane.showMessageDialog(this, "Please select a student!");
            return;
        }
        
        int studentId = Integer.parseInt(studentSelected.split(" - ")[0]);
        String studentName = studentSelected.split(" - ")[1];
        
        java.util.ArrayList<String> successList = new java.util.ArrayList<>();
        java.util.ArrayList<String> failList = new java.util.ArrayList<>();
        
        for (int i = 0; i < courseTable.getRowCount(); i++) {
            Boolean isSelected = (Boolean) tableModel.getValueAt(i, 0);
            
            if (isSelected != null && isSelected) {
                int courseId = (int) tableModel.getValueAt(i, 1);
                String courseName = (String) tableModel.getValueAt(i, 2);
                
                // Check if already registered
                String checkQuery = "SELECT * FROM registration WHERE student_id = " + studentId + " AND course_id = " + courseId;
                try {
                    ResultSet rs = DBConnection.executeQuery(checkQuery);
                    if (rs.next()) {
                        failList.add(courseName + " (Already registered)");
                        rs.close();
                        continue;
                    }
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                
                // Insert registration
                String insertQuery = "INSERT INTO registration (student_id, course_id, grade) VALUES (" + studentId + ", " + courseId + ", 'Pending')";
                int result = DBConnection.executeUpdate(insertQuery);
                
                if (result > 0) {
                    successList.add(courseName);
                } else {
                    failList.add(courseName + " (Database error)");
                }
            }
        }
        
        // Show results
        StringBuilder message = new StringBuilder();
        message.append("Student: ").append(studentName).append(" (ID: ").append(studentId).append(")\n\n");
        
        if (!successList.isEmpty()) {
            message.append("✅ SUCCESSFULLY REGISTERED:\n");
            for (String course : successList) {
                message.append("   • ").append(course).append("\n");
            }
        }
        
        if (!failList.isEmpty()) {
            if (!successList.isEmpty()) message.append("\n");
            message.append("❌ FAILED TO REGISTER:\n");
            for (String course : failList) {
                message.append("   • ").append(course).append("\n");
            }
        }
        
        if (!successList.isEmpty() || !failList.isEmpty()) {
            JOptionPane.showMessageDialog(this, message.toString());
            if (!successList.isEmpty()) {
                // Refresh course list to show updated available courses
                loadCourses();
            }
        } else {
            JOptionPane.showMessageDialog(this, "No courses selected! Please check the boxes next to courses to register.");
        }
    }
}