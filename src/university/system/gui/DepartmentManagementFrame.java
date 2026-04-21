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
public class DepartmentManagementFrame extends JFrame {
    private JTable deptTable;
    private DefaultTableModel tableModel;
    private JTextField nameField;
    private int selectedDeptId = -1;
    
    public DepartmentManagementFrame() {
        setTitle("Manage Departments");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Department Information"));
        
        formPanel.add(new JLabel("Department Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        
        addButton.addActionListener(e -> addDepartment());
        updateButton.addActionListener(e -> updateDepartment());
        deleteButton.addActionListener(e -> deleteDepartment());
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        String[] columns = {"ID", "Department Name"};
        tableModel = new DefaultTableModel(columns, 0);
        deptTable = new JTable(tableModel);
        deptTable.getSelectionModel().addListSelectionListener(e -> loadSelectedDepartment());
        
        JScrollPane scrollPane = new JScrollPane(deptTable);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        loadDepartments();
    }
    
    private void loadDepartments() {
        tableModel.setRowCount(0);
        try {
            ResultSet rs = DBConnection.executeQuery("SELECT * FROM department");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("department_id"),
                    rs.getString("department_name")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addDepartment() {
        String name = nameField.getText();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter department name!");
            return;
        }
        
        String query = "INSERT INTO department (department_name) VALUES ('" + name + "')";
        if (DBConnection.executeUpdate(query) > 0) {
            JOptionPane.showMessageDialog(this, "Department added successfully!");
            loadDepartments();
            clearForm();
        }
    }
    
    private void updateDepartment() {
        if (selectedDeptId == -1) {
            JOptionPane.showMessageDialog(this, "Select a department to update!");
            return;
        }
        
        String name = nameField.getText();
        String query = "UPDATE department SET department_name='" + name + "' WHERE department_id=" + selectedDeptId;
        
        if (DBConnection.executeUpdate(query) > 0) {
            JOptionPane.showMessageDialog(this, "Department updated successfully!");
            loadDepartments();
            clearForm();
        }
    }
    
    private void deleteDepartment() {
        if (selectedDeptId == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this department?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (DBConnection.executeUpdate("DELETE FROM department WHERE department_id=" + selectedDeptId) > 0) {
                JOptionPane.showMessageDialog(this, "Department deleted!");
                loadDepartments();
                clearForm();
            }
        }
    }
    
    private void loadSelectedDepartment() {
        int row = deptTable.getSelectedRow();
        if (row >= 0) {
            selectedDeptId = (int) tableModel.getValueAt(row, 0);
            nameField.setText((String) tableModel.getValueAt(row, 1));
        }
    }
    
    private void clearForm() {
        selectedDeptId = -1;
        nameField.setText("");
        deptTable.clearSelection();
    }
}