package edu.panpacific.supplies.controller;
import edu.panpacific.supplies.dto.RegisterForm;
import edu.panpacific.supplies.repository.UserRepository;
import edu.panpacific.supplies.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class AuthController {
  private final UserRepository users; private final RegistrationService reg;
  public AuthController(UserRepository u, RegistrationService r){users=u;reg=r;}
  @GetMapping("/") String root(){ return "redirect:/login"; }
  @GetMapping("/login") String login(){ return "login"; }
  @GetMapping("/register") String form(Model m){ m.addAttribute("form",new RegisterForm()); return "register"; }
  @PostMapping("/register")
  String submit(@Valid @ModelAttribute("form") RegisterForm f, BindingResult br){
    if(f.getPassword()!=null && !f.getPassword().equals(f.getConfirmPassword())) br.rejectValue("confirmPassword","mismatch","Passwords do not match");
    if(f.getUsername()!=null && users.existsByUsername(f.getUsername().trim())) br.rejectValue("username","dup","Username already taken");
    if(f.getEmail()!=null && users.existsByEmail(f.getEmail().trim().toLowerCase())) br.rejectValue("email","dup","Email already registered");
    if(br.hasErrors()) return "register";
    reg.register(f);
    return "redirect:/login?registered";
  }
}
