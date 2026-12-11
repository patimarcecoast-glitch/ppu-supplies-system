package edu.panpacific.supplies.service;
import edu.panpacific.supplies.model.AppUser;
import edu.panpacific.supplies.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class AppUserDetailsService implements UserDetailsService {
  private final UserRepository users;
  public AppUserDetailsService(UserRepository u){users=u;}
  @Override public UserDetails loadUserByUsername(String name) {
    AppUser u = users.findByUsername(name).orElseThrow(() -> new UsernameNotFoundException(name));
    return User.withUsername(u.getUsername()).password(u.getPassword()).disabled(!u.isActive())
      .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name()))).build();
  }
}
