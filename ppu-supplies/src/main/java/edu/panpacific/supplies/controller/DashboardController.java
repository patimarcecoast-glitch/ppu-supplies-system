package edu.panpacific.supplies.controller;
import edu.panpacific.supplies.model.Role;
import edu.panpacific.supplies.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
/** Phase 1 dashboards show live user counts from MySQL; request/inventory cards are added with their modules. */
@Controller
public class DashboardController {
  private final UserRepository users;
  public DashboardController(UserRepository u){users=u;}
  @GetMapping("/student/dashboard") String student(Model m){ return page(m,"Dashboard"); }
  @GetMapping("/officer/dashboard") String officer(Model m){ return page(m,"Dashboard"); }
  @GetMapping("/head/dashboard") String head(Model m){ return page(m,"Dashboard"); }
  @GetMapping("/guard/dashboard") String guard(Model m){ return page(m,"Dashboard"); }
  @GetMapping("/admin/dashboard") String admin(Model m){
    m.addAttribute("cards", new Object[][]{
      {"c-blue",users.count(),"Total Users"},{"c-green",users.countByActive(true),"Active Accounts"},{"c-red",users.countByActive(false),"Deactivated Accounts"},
      {"c-teal",users.countByRole(Role.STUDENT),"Students"},{"c-indigo",users.countByRole(Role.FACULTY),"Faculty"},{"c-amber",users.countByRole(Role.EMPLOYEE),"Employees"}});
    return page(m,"System Dashboard");
  }
  private String page(Model m,String title){ m.addAttribute("title",title); return "dashboard"; }
}
