package university.system.gui;

import university.system1.DBConnection;
import university.system1.UserSessionManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class StudentCourseRegistrationFrame extends JFrame {
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private int studentId;
    
    public StudentCourseRegistrationFrame() {
        studentId = UserSessionManager.getUserId();
        
        setTitle("Course Registration - " + UserSessionManager.getUserName());
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Student: " + UserSessionManager.getUserName()));
        
        JButton registerButton = new JButton("Register for Selected Courses");
        registerButton.addActionListener(e -> registerCourses());
        topPanel.add(registerButton);
        
        String[] columns = {"Select", "Course ID", "Course Name", "Credits", "Department"};
        
        // FIXED: Proper checkbox table model
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0; // Only Select column editable
            }
        };
        
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(30);
        courseTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        
        loadAvailableCourses();
        
        JScrollPane scrollPane = new JScrollPane(courseTable);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private void loadAvailableCourses() {
        tableModel.setRowCount(0);
        try {
            String query = "SELECT c.course_id, c.course_name, c.credits, d.department_name " +
                          "FROM course c " +
                          "LEFT JOIN department d ON c.department_id = d.department_id " +
                          "WHERE c.course_id NOT IN (SELECT course_id FROM registration WHERE student_id = " + studentId + ")";
            
            ResultSet rs = DBConnection.executeQuery(query);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    false,  // Checkbox unchecked by default
                    rs.getInt("course_id"),
                    rs.getString("course_name"),
                    rs.getInt("credits"),
                    rs.getString("department_name")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void registerCourses() {
    int registeredCount = 0;
    
    for (int i = 0; i < courseTable.getRowCount(); i++) {
        // Try both ways to get checkbox value
        Object value = tableModel.getValueAt(i, 0);
        System.out.println("Row " + i + " value: " + value + " | type: " + (value == null ? "null" : value.getClass()));
        
        boolean isSelected = false;
        if (value instanceof Boolean) {
            isSelected = (Boolean) value;
        } else if (value instanceof String) {
            isSelected = "true".equalsIgnoreCase((String) value);
        }
        
        if (isSelected) {
            int courseId = (int) tableModel.getValueAt(i, 1);
            String courseName = (String) tableModel.getValueAt(i, 2);
            
            System.out.println("Registering: " + courseName);
            
            String query = "INSERT INTO registration (student_id, course_id, grade) VALUES (" + studentId + ", " + courseId + ", 'Pending')";
            int result = DBConnection.executeUpdate(query);
            
            if (result > 0) {
                registeredCount++;
            }
        }
    }
    
    System.out.println("Total registered: " + registeredCount);
    
    if (registeredCount > 0) {
        JOptionPane.showMessageDialog(this, "Registered for " + registeredCount + " courses!");
        dispose();
    } else {
        JOptionPane.showMessageDialog(this, "No courses selected!");
    }
}
}