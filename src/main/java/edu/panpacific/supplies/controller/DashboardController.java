package edu.panpacific.supplies.controller;
import edu.panpacific.supplies.model.Role;
import edu.panpacific.supplies.repository.UserRepository;
import edu.panpacific.supplies.service.RequestService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
/** Dashboards read live counts from MySQL. */
@Controller
public class DashboardController {
  private final UserRepository users; private final RequestService svc; private final edu.panpacific.supplies.service.PassService passes;
  public DashboardController(UserRepository u,RequestService s,edu.panpacific.supplies.service.PassService p){users=u;svc=s;passes=p;}
  private long uid(Authentication a){ return users.findByUsername(a.getName()).orElseThrow().getId(); }
  private String page(Model m,Object cards,List<?> recent,String base){ m.addAttribute("title","Dashboard"); m.addAttribute("cards",cards); m.addAttribute("recent",recent==null?null:recent.subList(0,Math.min(5,recent.size()))); m.addAttribute("base",base); return "dashboard"; }
  @GetMapping("/student/dashboard") String student(Authentication a,Model m){ long id=uid(a); return page(m,svc.cards("student",id),svc.requests(id,null,null),"/student"); }
  @GetMapping("/officer/dashboard") String officer(Model m){
    List<Object> cards=new java.util.ArrayList<>(svc.cards("officer",null)); cards.addAll(passes.summaryCards());
    return page(m,cards,svc.requests(null,null,null),"/officer"); }
  @GetMapping("/head/dashboard") String head(Model m){ return page(m,svc.cards("head",null),svc.requests(null,List.of("Endorsed"),null),"/head"); }
  @GetMapping("/guard/dashboard") String guard(Model m){
    m.addAttribute("note","Temporary pass review, verification, revoking and reports are handled by the Supplies Officer. No tasks are assigned to this role at the moment.");
    return page(m,passes.summaryCards().subList(1,2),null,"/guard"); }
  @GetMapping("/admin/dashboard") String admin(Model m){
    return page(m,List.of(new Object[]{"c-blue",users.count(),"Total Users"},new Object[]{"c-green",users.countByActive(true),"Active Accounts"},new Object[]{"c-red",users.countByActive(false),"Deactivated Accounts"},
      new Object[]{"c-teal",users.countByRole(Role.STUDENT),"Students"},new Object[]{"c-indigo",users.countByRole(Role.FACULTY),"Faculty"},new Object[]{"c-amber",users.countByRole(Role.EMPLOYEE),"Employees"}),null,"/admin"); }
}