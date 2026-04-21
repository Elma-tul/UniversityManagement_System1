/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package university.system.gui;

import university.system1.UserSessionManager;
import javax.swing.*;
import java.awt.*;

public class StudentDashboardFrame extends JFrame {
    
    public StudentDashboardFrame() {
        setTitle("Student Dashboard - Welcome " + UserSessionManager.getUserName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JMenuBar menuBar = new JMenuBar();
        
        // Registration Menu
        JMenu regMenu = new JMenu("Registration");
        JMenuItem registerItem = new JMenuItem("Register for Courses");
        registerItem.addActionListener(e -> new StudentCourseRegistrationFrame().setVisible(true));
        regMenu.add(registerItem);
        

        JMenuItem viewRegItem = new JMenuItem("My Registrations & Grades");
viewRegItem.addActionListener(e -> new StudentGradeViewFrame().setVisible(true));
regMenu.add(viewRegItem);
        
        // Schedule Menu
        JMenu scheduleMenu = new JMenu("Schedule");
        JMenuItem viewScheduleItem = new JMenuItem("View Class Schedule");
        viewScheduleItem.addActionListener(e -> new ViewScheduleFrame().setVisible(true));
        scheduleMenu.add(viewScheduleItem);
        
        // Faculty Menu
        JMenu facultyMenu = new JMenu("Faculty");
        JMenuItem viewFacultyItem = new JMenuItem("View Faculty Information");
        viewFacultyItem.addActionListener(e -> new StudentFacultyViewFrame().setVisible(true));
        facultyMenu.add(viewFacultyItem);
        
        // Logout
        JMenu logoutMenu = new JMenu("System");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
                           "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                UserSessionManager.logout();
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        logoutMenu.add(logoutItem);
        
        menuBar.add(regMenu);
        menuBar.add(scheduleMenu);
        menuBar.add(facultyMenu);
        menuBar.add(logoutMenu);
        
        setJMenuBar(menuBar);
        
        // Welcome Panel
        JPanel welcomePanel = new JPanel();
        welcomePanel.setBackground(new Color(240, 248, 255));
        JLabel welcomeLabel = new JLabel("Welcome " + UserSessionManager.getUserName() + "!", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(0, 51, 102));
        welcomePanel.add(welcomeLabel);
        
        JLabel infoLabel = new JLabel("You can register for courses, view your grades, and check schedule", JLabel.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        welcomePanel.add(infoLabel);
        
        add(welcomePanel);
    }
}
