package edu.panpacific.supplies.model;
public enum Role {
  STUDENT("Student","/student/dashboard"), FACULTY("Faculty Member","/student/dashboard"), EMPLOYEE("School Employee","/student/dashboard"),
  OFFICER("Supplies Officer","/officer/dashboard"), HEAD("Head of Administration","/head/dashboard"),
  GUARD("Authorized Personnel","/guard/dashboard"), ADMIN("Administrator","/admin/dashboard");
  public final String label, home;
  Role(String l,String h){label=l;home=h;}
  public String getLabel(){return label;} public String getHome(){return home;}
}
