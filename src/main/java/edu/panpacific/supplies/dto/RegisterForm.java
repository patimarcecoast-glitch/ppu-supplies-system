package edu.panpacific.supplies.dto;
import jakarta.validation.constraints.*;
public class RegisterForm {
  @NotBlank private String fullName;
  @NotBlank @Email private String email;
  @NotBlank private String userType = "STUDENT";
  @NotBlank private String department;
  private String idNumber, courseSection;
  @NotBlank @Size(min=3,max=50) @Pattern(regexp="[A-Za-z0-9._-]+",message="Letters, numbers, . _ - only") private String username;
  @NotBlank @Size(min=6,message="Password must be at least 6 characters") private String password;
  @NotBlank private String confirmPassword;
  public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public String getEmail(){return email;} public void setEmail(String v){email=v;}
  public String getUserType(){return userType;} public void setUserType(String v){userType=v;}
  public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
  public String getIdNumber(){return idNumber;} public void setIdNumber(String v){idNumber=v;}
  public String getCourseSection(){return courseSection;} public void setCourseSection(String v){courseSection=v;}
  public String getUsername(){return username;} public void setUsername(String v){username=v;}
  public String getPassword(){return password;} public void setPassword(String v){password=v;}
  public String getConfirmPassword(){return confirmPassword;} public void setConfirmPassword(String v){confirmPassword=v;}
}
