package edu.panpacific.supplies.config;
import edu.panpacific.supplies.model.*;
import edu.panpacific.supplies.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;
/** Supplies the logged-in user, role label and the role's sidebar links to every page. New modules add links here. */
@ControllerAdvice
public class NavAdvice {
  private final UserRepository users;
  public NavAdvice(UserRepository u){users=u;}
  @ModelAttribute("me") AppUser me(Authentication a){ return a==null?null:users.findByUsername(a.getName()).orElse(null); }
  @ModelAttribute("nav") List<String[]> nav(Authentication a){
    AppUser u = me(a); if(u==null) return List.of();
    List<String[]> l = new ArrayList<>(); l.add(new String[]{"Dashboard", u.getRole().home});
    switch (u.getRole()) {
      case STUDENT, FACULTY, EMPLOYEE -> { l.add(new String[]{"Available Supplies","/student/supplies"}); l.add(new String[]{"Submit Request","/student/request/new"}); l.add(new String[]{"My Requests","/student/requests"}); }
      case OFFICER -> { l.add(new String[]{"Supplies","/officer/supplies"}); l.add(new String[]{"Categories","/officer/categories"}); l.add(new String[]{"All Requests","/officer/requests"}); l.add(new String[]{"Supply Releasing","/officer/releasing"}); }
      case HEAD -> { l.add(new String[]{"Pending Approval","/head/pending"}); l.add(new String[]{"Approval History","/head/history"}); }
      default -> { }
    }
    return l;
  }
}
