package edu.panpacific.supplies.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="users")
public class AppUser {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(nullable=false,unique=true) private String username;
  @Column(nullable=false) private String password;
  @Column(name="full_name",nullable=false) private String fullName;
  @Column(nullable=false,unique=true) private String email;
  @Enumerated(EnumType.STRING) @Column(nullable=false) private Role role;
  @Column(name="department_id") private Integer departmentId;
  @Column(name="id_number") private String idNumber;
  @Column(name="course_section") private String courseSection;
  @Column(nullable=false) private boolean active=true;
  @Column(name="created_at",insertable=false,updatable=false) private LocalDateTime createdAt;
  public Long getId(){return id;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
  public String getPassword(){return password;} public void setPassword(String v){password=v;}
  public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public String getEmail(){return email;} public void setEmail(String v){email=v;}
  public Role getRole(){return role;} public void setRole(Role v){role=v;}
  public Integer getDepartmentId(){return departmentId;} public void setDepartmentId(Integer v){departmentId=v;}
  public String getIdNumber(){return idNumber;} public void setIdNumber(String v){idNumber=v;}
  public String getCourseSection(){return courseSection;} public void setCourseSection(String v){courseSection=v;}
  public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
