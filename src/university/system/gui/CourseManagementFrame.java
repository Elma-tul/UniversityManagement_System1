/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package university.system.gui;

import university.system1.DBConnection;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class CourseManagementFrame extends JFrame {
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, creditsField;
    private JComboBox<String> deptCombo;
    private int selectedCourseId = -1;
    
    public CourseManagementFrame() {
        setTitle("Manage Courses");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Course Information"));
        
        formPanel.add(new JLabel("Course Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);
        
        formPanel.add(new JLabel("Credits:"));
        creditsField = new JTextField();
        formPanel.add(creditsField);
        
        formPanel.add(new JLabel("Department:"));
        deptCombo = new JComboBox<>();
        loadDepartments();
        formPanel.add(deptCombo);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        
        addButton.addActionListener(e -> addCourse());
        updateButton.addActionListener(e -> updateCourse());
        deleteButton.addActionListener(e -> deleteCourse());
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        String[] columns = {"ID", "Course Name", "Credits", "Department"};
        tableModel = new DefaultTableModel(columns, 0);
        courseTable = new JTable(tableModel);
        courseTable.getSelectionModel().addListSelectionListener(e -> loadSelectedCourse());
        
        JScrollPane scrollPane = new JScrollPane(courseTable);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        loadCourses();
    }
    
    private void loadDepartments() {
        try {
            ResultSet rs = DBConnection.executeQuery("SELECT department_id, department_name FROM department");
            while (rs.next()) {
                deptCombo.addItem(rs.getInt("department_id") + " - " + rs.getString("department_name"));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadCourses() {
        tableModel.setRowCount(0);
        try {
            String query = "SELECT c.*, d.department_name FROM course c " +
                          "LEFT JOIN department d ON c.department_id = d.department_id";
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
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
    
   // FIND THIS METHOD: private void addCourse()
// REPLACE with this:

private void addCourse() {
    String courseIdStr = JOptionPane.showInputDialog(this, "Enter Course ID (e.g., 201):");
    String name = nameField.getText();
    String credits = creditsField.getText();
    String deptSelected = (String) deptCombo.getSelectedItem();
    int deptId = Integer.parseInt(deptSelected.split(" - ")[0]);
    
    if (courseIdStr == null || courseIdStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Course ID is required!");
        return;
    }
    
    int courseId = Integer.parseInt(courseIdStr);
    
    if (name.isEmpty() || credits.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please fill all fields!");
        return;
    }
    
    // Check if course ID already exists
    String checkQuery = "SELECT course_id FROM course WHERE course_id = " + courseId;
    ResultSet rs = DBConnection.executeQuery(checkQuery);
    try {
        if (rs.next()) {
            JOptionPane.showMessageDialog(this, "Course ID already exists! Use a different ID.");
            rs.close();
            return;
        }
        rs.close();
    } catch (SQLException e) {
        e.printStackTrace();
    }
    
    // INSERT with manual course_id
    String query = String.format("INSERT INTO course (course_id, course_name, credits, department_id) VALUES (%d, '%s', %s, %d)",
                  courseId, name, credits, deptId);
    
    if (DBConnection.executeUpdate(query) > 0) {
        JOptionPane.showMessageDialog(this, "Course added successfully! ID: " + courseId);
        loadCourses();
        clearForm();
    } else {
        JOptionPane.showMessageDialog(this, "Failed to add course!");
    }
}
    
    private void updateCourse() {
        if (selectedCourseId == -1) {
            JOptionPane.showMessageDialog(this, "Select a course to update!");
            return;
        }
        
        String name = nameField.getText();
        String credits = creditsField.getText();
        String deptSelected = (String) deptCombo.getSelectedItem();
        int deptId = Integer.parseInt(deptSelected.split(" - ")[0]);
        
        String query = String.format("UPDATE course SET course_name='%s', credits=%s, department_id=%d WHERE course_id=%d",
                      name, credits, deptId, selectedCourseId);
        
        if (DBConnection.executeUpdate(query) > 0) {
            JOptionPane.showMessageDialog(this, "Course updated successfully!");
            loadCourses();
            clearForm();
        }
    }
    
    private void deleteCourse() {
        if (selectedCourseId == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (DBConnection.executeUpdate("DELETE FROM course WHERE course_id=" + selectedCourseId) > 0) {
                JOptionPane.showMessageDialog(this, "Course deleted!");
                loadCourses();
                clearForm();
            }
        }
    }
    
    private void loadSelectedCourse() {
        int row = courseTable.getSelectedRow();
        if (row >= 0) {
            selectedCourseId = (int) tableModel.getValueAt(row, 0);
            nameField.setText((String) tableModel.getValueAt(row, 1));
            creditsField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
            
            String deptName = (String) tableModel.getValueAt(row, 3);
            for (int i = 0; i < deptCombo.getItemCount(); i++) {
                if (deptCombo.getItemAt(i).contains(deptName)) {
                    deptCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    private void clearForm() {
        selectedCourseId = -1;
        nameField.setText("");
        creditsField.setText("");
        deptCombo.setSelectedIndex(0);
        courseTable.clearSelection();
    }
}