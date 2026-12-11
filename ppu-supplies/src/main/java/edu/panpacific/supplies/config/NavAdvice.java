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
    return l;
  }
}
