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


public class FacultyManagementFrame extends JFrame {
    
private JTable facultyTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, emailField;
    private JComboBox<String> deptCombo;
    private int selectedFacultyId = -1;
    
    public FacultyManagementFrame() {
        setTitle("Manage Faculty");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Faculty Information"));
        
        formPanel.add(new JLabel("Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);
        
        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);
        
        formPanel.add(new JLabel("Department:"));
        deptCombo = new JComboBox<>();
        loadDepartments();
        formPanel.add(deptCombo);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        
        addButton.addActionListener(e -> addFaculty());
        updateButton.addActionListener(e -> updateFaculty());
        deleteButton.addActionListener(e -> deleteFaculty());
        clearButton.addActionListener(e -> clearForm());
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        String[] columns = {"ID", "Name", "Email", "Department"};
        tableModel = new DefaultTableModel(columns, 0);
        facultyTable = new JTable(tableModel);
        facultyTable.getSelectionModel().addListSelectionListener(e -> loadSelectedFaculty());
        
        JScrollPane scrollPane = new JScrollPane(facultyTable);
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        loadFaculty();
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
    
    private void loadFaculty() {
        tableModel.setRowCount(0);
        try {
            String query = "SELECT f.*, d.department_name FROM faculty f " +
                          "LEFT JOIN department d ON f.department_id = d.department_id";
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("faculty_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("department_name")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // FIND THIS METHOD: private void addFaculty()
// REPLACE with this:

private void addFaculty() {
    String facultyIdStr = JOptionPane.showInputDialog(this, "Enter Faculty ID (e.g., 101):");
    String name = nameField.getText();
    String email = emailField.getText();
    String deptSelected = (String) deptCombo.getSelectedItem();
    int deptId = Integer.parseInt(deptSelected.split(" - ")[0]);
    
    if (facultyIdStr == null || facultyIdStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Faculty ID is required!");
        return;
    }
    
    int facultyId = Integer.parseInt(facultyIdStr);
    
    if (name.isEmpty() || email.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Name and Email are required!");
        return;
    }
    
    // Check if faculty ID already exists
    String checkQuery = "SELECT faculty_id FROM faculty WHERE faculty_id = " + facultyId;
    ResultSet rs = DBConnection.executeQuery(checkQuery);
    try {
        if (rs.next()) {
            JOptionPane.showMessageDialog(this, "Faculty ID already exists! Use a different ID.");
            rs.close();
            return;
        }
        rs.close();
    } catch (SQLException e) {
        e.printStackTrace();
    }
    
    // INSERT with manual faculty_id
    String query = String.format("INSERT INTO faculty (faculty_id, name, email, phn_no, department_id, password, status) VALUES (%d, '%s', '%s', '%s', %d, 'faculty123', 'active')",
                  facultyId, name, email, "", deptId);
    
    if (DBConnection.executeUpdate(query) > 0) {
        JOptionPane.showMessageDialog(this, "Faculty added successfully! ID: " + facultyId);
        loadFaculty();
        clearForm();
    } else {
        JOptionPane.showMessageDialog(this, "Failed to add faculty!");
    }
}
    
    private void updateFaculty() {
        if (selectedFacultyId == -1) {
            JOptionPane.showMessageDialog(this, "Select a faculty member to update!");
            return;
        }
        
        String name = nameField.getText();
        String email = emailField.getText();
        String deptSelected = (String) deptCombo.getSelectedItem();
        int deptId = Integer.parseInt(deptSelected.split(" - ")[0]);
        
        String query = String.format("UPDATE faculty SET name='%s', email='%s', department_id=%d WHERE faculty_id=%d",
                      name, email, deptId, selectedFacultyId);
        
        if (DBConnection.executeUpdate(query) > 0) {
            JOptionPane.showMessageDialog(this, "Faculty updated successfully!");
            loadFaculty();
            clearForm();
        }
    }
    
    private void deleteFaculty() {
        if (selectedFacultyId == -1) return;
        
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this faculty member?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (DBConnection.executeUpdate("DELETE FROM faculty WHERE faculty_id=" + selectedFacultyId) > 0) {
                JOptionPane.showMessageDialog(this, "Faculty deleted!");
                loadFaculty();
                clearForm();
            }
        }
    }
    
    private void loadSelectedFaculty() {
        int row = facultyTable.getSelectedRow();
        if (row >= 0) {
            selectedFacultyId = (int) tableModel.getValueAt(row, 0);
            nameField.setText((String) tableModel.getValueAt(row, 1));
            emailField.setText((String) tableModel.getValueAt(row, 2));
            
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
        selectedFacultyId = -1;
        nameField.setText("");
        emailField.setText("");
        deptCombo.setSelectedIndex(0);
        facultyTable.clearSelection();
    }
}