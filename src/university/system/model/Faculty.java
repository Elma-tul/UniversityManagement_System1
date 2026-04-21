/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package university.system.model;

/**
 *
 * @author M&MLG
 */
public class Faculty {
    private int facultyId;
    private String name;
    private String email;
    private int departmentId;
    
    public Faculty() {}
    
    public Faculty(String name, String email, int departmentId) {
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
    }
    
    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
}


