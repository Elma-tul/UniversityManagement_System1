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

public class StudentManagementFrame extends JFrame {
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, emailField, phoneField;
    private JComboBox<String> deptCombo;
    private int selectedStudentId = -1;
    
    public StudentManagementFrame() {
        setTitle("Manage Students");
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Information"));
        formPanel.setPreferredSize(new Dimension(300, 200));
        
        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);
        
        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);
        
        formPanel.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        formPanel.add(phoneField);
        
        formPanel.add(new JLabel("Department:"));
        deptCombo = new JComboBox<>();
        loadDepartments();
        formPanel.add(deptCombo);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        
        addButton.addActionListener(e -> addStudent());
        updateButton.addActionListener(e -> updateStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        String[] columns = {"ID", "Name", "Email", "Phone", "Department"};
        tableModel = new DefaultTableModel(columns, 0);
        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.getSelectionModel().addListSelectionListener(e -> loadSelectedStudent());
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        loadStudents();
    }
    
    private void loadDepartments() {
        try {
            String query = "SELECT department_id, department_name FROM department";
            ResultSet rs = DBConnection.executeQuery(query);
            deptCombo.removeAllItems();
            while (rs.next()) {
                deptCombo.addItem(rs.getInt("department_id") + " - " + rs.getString("department_name"));
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadStudents() {
        tableModel.setRowCount(0);
        try {
            String query = "SELECT s.*, d.department_name FROM student s " +
                          "LEFT JOIN department d ON s.department_id = d.department_id";
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("department_name")
                };
                tableModel.addRow(row);
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // FIND THIS METHOD: private void addStudent()
// REPLACE with this:

private void addStudent() {
    String studentIdStr = JOptionPane.showInputDialog(this, "Enter Student ID (e.g., 1001):");
    String name = nameField.getText();
    String email = emailField.getText();
    String phone = phoneField.getText();
    String deptSelected = (String) deptCombo.getSelectedItem();
    int deptId = Integer.parseInt(deptSelected.split(" - ")[0]);
    
    if (studentIdStr == null || studentIdStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Student ID is required!");
        return;
    }
    
    int studentId = Integer.parseInt(studentIdStr);
    
    if (name.isEmpty() || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Name and Email are required!");
        return;
    }
    
    // Check if student ID already exists
    String checkQuery = "SELECT student_id FROM student WHERE student_id = " + studentId;
    ResultSet rs = DBConnection.executeQuery(checkQuery);
    try {
        if (rs.next()) {
            JOptionPane.showMessageDialog(this, "Student ID already exists! Use a different ID.");
            rs.close();
            return;
        }
        rs.close();
    } catch (SQLException e) {
        e.printStackTrace();
    }
    
    // INSERT with manual student_id
    String query = String.format("INSERT INTO student (student_id, name, email, phone, department_id, password, status) VALUES (%d, '%s', '%s', '%s', %d, 'student123', 'active')",
                  studentId, name, email, phone, deptId);
    
    int result = DBConnection.executeUpdate(query);
    if (result > 0) {
        JOptionPane.showMessageDialog(this, "Student added successfully! ID: " + studentId);
        loadStudents();
        clearForm();
    } else {
        JOptionPane.showMessageDialog(this, "Failed to add student!");
    }
}
    
    private void updateStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to update!");
            return;
        }
        
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String deptSelected = (String) deptCombo.getSelectedItem();
        int deptId = Integer.parseInt(deptSelected.split(" - ")[0]);
        
        String query = String.format("UPDATE student SET name='%s', email='%s', phone='%s', department_id=%d WHERE student_id=%d",
                      name, email, phone, deptId, selectedStudentId);
        
        int result = DBConnection.executeUpdate(query);
        if (result > 0) {
            JOptionPane.showMessageDialog(this, "Student updated successfully!");
            loadStudents();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update student!");
        }
    }
    
    private void deleteStudent() {
        if (selectedStudentId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this student?", 
                       "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            String query = "DELETE FROM student WHERE student_id=" + selectedStudentId;
            int result = DBConnection.executeUpdate(query);
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                loadStudents();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student!");
            }
        }
    }
    
    private void loadSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow >= 0) {
            selectedStudentId = (int) tableModel.getValueAt(selectedRow, 0);
            nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            emailField.setText((String) tableModel.getValueAt(selectedRow, 2));
            phoneField.setText((String) tableModel.getValueAt(selectedRow, 3));
            
            String deptName = (String) tableModel.getValueAt(selectedRow, 4);
            for (int i = 0; i < deptCombo.getItemCount(); i++) {
                if (deptCombo.getItemAt(i).contains(deptName)) {
                    deptCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    private void clearForm() {
        selectedStudentId = -1;
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        deptCombo.setSelectedIndex(0);
        studentTable.clearSelection();
    }
}