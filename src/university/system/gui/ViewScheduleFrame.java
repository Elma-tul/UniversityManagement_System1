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

public class ViewScheduleFrame extends JFrame {
    private JTable scheduleTable;
    private DefaultTableModel tableModel;
    
    public ViewScheduleFrame() {
        setTitle("Class Schedule");
        setSize(800, 500);
        setLocationRelativeTo(null);
        
        String[] columns = {"Course Name", "Faculty", "Room No", "Day", "Time"};
        tableModel = new DefaultTableModel(columns, 0);
        scheduleTable = new JTable(tableModel);
        
        loadSchedule();
        
        JScrollPane scrollPane = new JScrollPane(scheduleTable);
        add(scrollPane);
    }
    
    private void loadSchedule() {
        try {
            String query = "SELECT c.course_name, f.name as faculty_name, cl.room_no, cs.day, cs.time " +
                          "FROM class_schedule cs " +
                          "JOIN class cl ON cs.class_id = cl.class_id " +
                          "JOIN course c ON cl.course_id = c.course_id " +
                          "LEFT JOIN faculty f ON cl.faculty_id = f.faculty_id " +
                          "ORDER BY FIELD(cs.day, 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday'), cs.time";
            
            ResultSet rs = DBConnection.executeQuery(query);
            
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("course_name"),
                    rs.getString("faculty_name"),
                    rs.getString("room_no"),
                    rs.getString("day"),
                    rs.getString("time")
                });
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
