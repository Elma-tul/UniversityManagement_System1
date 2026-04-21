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

public class StudentFacultyViewFrame extends JFrame {
    private JTable facultyTable;
    private DefaultTableModel tableModel;
    
    public StudentFacultyViewFrame() {
        setTitle("Faculty Information");
        setSize(700, 400);
        setLocationRelativeTo(null);
        
        String[] columns = {"Faculty ID", "Name", "Email", "Phone", "Department"};
        tableModel = new DefaultTableModel(columns, 0);
        facultyTable = new JTable(tableModel);
        
        loadFaculty();
        
        JScrollPane scrollPane = new JScrollPane(facultyTable);
        add(scrollPane);
    }
    
    private void loadFaculty() {
        try {
            String query = "SELECT f.faculty_id, f.name, f.email, f.phn_no, d.department_name " +
                          "FROM faculty f " +
                          "LEFT JOIN department d ON f.department_id = d.department_id";
            
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("faculty_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phn_no"),
                    rs.getString("department_name")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}