package university.system.gui;  // Change to your package name

import university.system1.UserSessionManager;
import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    
    public DashboardFrame() {
        // ✅ ADD THIS ADMIN CHECK AT THE VERY START
        if (!UserSessionManager.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Access Denied! Admin only.");
            new LoginFrame().setVisible(true);
            dispose();
            return;
        }
        
        setTitle("Admin Dashboard - Welcome " + UserSessionManager.getUserName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JMenuBar menuBar = new JMenuBar();
        
        // Students Menu
        JMenu studentMenu = new JMenu("Students");
        JMenuItem addStudentItem = new JMenuItem("Manage Students");
        addStudentItem.addActionListener(e -> new StudentManagementFrame().setVisible(true));
        studentMenu.add(addStudentItem);
        
        // Courses Menu
        JMenu courseMenu = new JMenu("Courses");
        JMenuItem manageCourseItem = new JMenuItem("Manage Courses");
        manageCourseItem.addActionListener(e -> new CourseManagementFrame().setVisible(true));
        courseMenu.add(manageCourseItem);
        
        // Faculty Menu
        JMenu facultyMenu = new JMenu("Faculty");
        JMenuItem manageFacultyItem = new JMenuItem("Manage Faculty");
        manageFacultyItem.addActionListener(e -> new FacultyManagementFrame().setVisible(true));
        facultyMenu.add(manageFacultyItem);
        
        // Departments Menu
        JMenu deptMenu = new JMenu("Departments");
        JMenuItem manageDeptItem = new JMenuItem("Manage Departments");
        manageDeptItem.addActionListener(e -> new DepartmentManagementFrame().setVisible(true));
        deptMenu.add(manageDeptItem);
        
        // Registration Menu
        JMenu regMenu = new JMenu("Registration");
        JMenuItem registerCourseItem = new JMenuItem("Course Registration");
        registerCourseItem.addActionListener(e -> new CourseRegistrationFrame().setVisible(true));
        JMenuItem viewRegistrationItem = new JMenuItem("View Registrations");
        viewRegistrationItem.addActionListener(e -> new ViewRegistrationsFrame().setVisible(true));
        regMenu.add(registerCourseItem);
        regMenu.add(viewRegistrationItem);
        
        // Grades Menu
        JMenu gradeMenu = new JMenu("Grades");
                JMenuItem viewGradesItem = new JMenuItem("View All Grades");
        viewGradesItem.addActionListener(e -> new ViewRegistrationsFrame().setVisible(true));
        gradeMenu.add(viewGradesItem);
        
        // Schedule Menu
        JMenu scheduleMenu = new JMenu("Schedule");
        JMenuItem viewScheduleItem = new JMenuItem("View Class Schedule");
        viewScheduleItem.addActionListener(e -> new ViewScheduleFrame().setVisible(true));
        scheduleMenu.add(viewScheduleItem);
        
        // Add all menus
        menuBar.add(studentMenu);
        menuBar.add(courseMenu);
        menuBar.add(facultyMenu);
        menuBar.add(deptMenu);
        menuBar.add(regMenu);
        menuBar.add(gradeMenu);
        menuBar.add(scheduleMenu);
        
        // System Menu with Logout
        JMenu systemMenu = new JMenu("System");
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
        systemMenu.add(logoutItem);
        menuBar.add(systemMenu);
        
        setJMenuBar(menuBar);
        
        // Welcome Panel
        JPanel welcomePanel = new JPanel();
        welcomePanel.setBackground(new Color(240, 248, 255));
        JLabel welcomeLabel = new JLabel("Welcome to University Management System", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setForeground(new Color(0, 51, 102));
        welcomePanel.add(welcomeLabel);
        
        JLabel infoLabel = new JLabel("Use the menu above to manage students, courses, faculty, and registrations", JLabel.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        welcomePanel.add(infoLabel);
        
        add(welcomePanel);
    }
}