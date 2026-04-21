package university.system.gui;

import university.system1.UserSessionManager;
import javax.swing.*;
import java.awt.*;

public class FacultyDashboardFrame extends JFrame {
    
    public FacultyDashboardFrame() {
        setTitle("Faculty Dashboard - Welcome " + UserSessionManager.getUserName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JMenuBar menuBar = new JMenuBar();
        
        // Grade Menu
        JMenu gradeMenu = new JMenu("Grades");
        JMenuItem updateGradeItem = new JMenuItem("Update Student Grades");
        updateGradeItem.addActionListener(e -> new FacultyGradeUpdateFrame().setVisible(true));
        gradeMenu.add(updateGradeItem);
        
        JMenuItem viewStudentsItem = new JMenuItem("View My Students");
        viewStudentsItem.addActionListener(e -> new FacultyStudentViewFrame().setVisible(true));
        gradeMenu.add(viewStudentsItem);
        
        // Schedule Menu
        JMenu scheduleMenu = new JMenu("Schedule");
        JMenuItem viewScheduleItem = new JMenuItem("View Class Schedule");
        viewScheduleItem.addActionListener(e -> new ViewScheduleFrame().setVisible(true));
        scheduleMenu.add(viewScheduleItem);
        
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
        
        menuBar.add(gradeMenu);
        menuBar.add(scheduleMenu);
        menuBar.add(logoutMenu);
        
        setJMenuBar(menuBar);
        
        // Welcome Panel
        JPanel welcomePanel = new JPanel();
        welcomePanel.setBackground(new Color(240, 248, 255));
        JLabel welcomeLabel = new JLabel("Welcome Professor " + UserSessionManager.getUserName() + "!", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(0, 51, 102));
        welcomePanel.add(welcomeLabel);
        
        JLabel infoLabel = new JLabel("You can update grades for your courses and view your schedule", JLabel.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        welcomePanel.add(infoLabel);
        
        add(welcomePanel);
    }
}