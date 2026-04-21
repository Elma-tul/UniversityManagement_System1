
package university.system.model;

public class Student {
    private int studentId;
    private String name;
    private String email;
    private String phone;
    private int departmentId;
    
    public Student() {}
    
    public Student(String name, String email, String phone, int departmentId) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.departmentId = departmentId;
    }
    
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public int getDepartmentId() { return departmentId; }
    public void setDepartmentId(int departmentId) { this.departmentId = departmentId; }
}

 