package edu.panpacific.supplies.config;
import edu.panpacific.supplies.model.*;
import edu.panpacific.supplies.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
/** Creates one default account per staff role on first run. Change these passwords after first login. */
@Component
public class DataSeeder implements CommandLineRunner {
  private final UserRepository users; private final PasswordEncoder enc;
  public DataSeeder(UserRepository u, PasswordEncoder e){users=u;enc=e;}
  @Override public void run(String... args) {
    seed("admin","System Administrator",Role.ADMIN); seed("officer","Supplies Officer",Role.OFFICER);
    seed("head","Head of Administration",Role.HEAD); seed("guard","Authorized Personnel",Role.GUARD);
  }
  private void seed(String name,String full,Role role){
    if(users.existsByUsername(name)) return;
    AppUser u=new AppUser(); u.setUsername(name); u.setFullName(full); u.setEmail(name+"@panpacific.edu.ph");
    u.setRole(role); u.setPassword(enc.encode(name+"123")); users.save(u);
  }
}
