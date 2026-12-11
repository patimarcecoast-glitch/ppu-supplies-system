package edu.panpacific.supplies.service;
import edu.panpacific.supplies.dto.RegisterForm;
import edu.panpacific.supplies.model.*;
import edu.panpacific.supplies.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class RegistrationService {
  private final UserRepository users; private final DepartmentRepository depts; private final PasswordEncoder enc;
  public RegistrationService(UserRepository u, DepartmentRepository d, PasswordEncoder e){users=u;depts=d;enc=e;}
  @Transactional
  public void register(RegisterForm f) {
    Role role = switch (f.getUserType()) { case "FACULTY" -> Role.FACULTY; case "EMPLOYEE" -> Role.EMPLOYEE; default -> Role.STUDENT; };
    Department d = depts.findByName(f.getDepartment().trim()).orElseGet(() -> { Department n = new Department(); n.setName(f.getDepartment().trim()); return depts.save(n); });
    AppUser u = new AppUser();
    u.setUsername(f.getUsername().trim()); u.setPassword(enc.encode(f.getPassword()));
    u.setFullName(f.getFullName().trim()); u.setEmail(f.getEmail().trim().toLowerCase());
    u.setRole(role); u.setDepartmentId(d.getId());
    if (role == Role.STUDENT) { u.setIdNumber(f.getIdNumber()); u.setCourseSection(f.getCourseSection()); }
    users.save(u);
  }
}
