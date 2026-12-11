package edu.panpacific.supplies.config;
import edu.panpacific.supplies.model.Role;
import org.springframework.context.annotation.*;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
  @Bean PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }
  @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
    http.authorizeHttpRequests(a -> a
        .requestMatchers("/css/**","/js/**","/img/**","/login","/register","/error").permitAll()
        .requestMatchers("/student/**").hasAnyRole("STUDENT","FACULTY","EMPLOYEE")
        .requestMatchers("/officer/**").hasRole("OFFICER")
        .requestMatchers("/head/**").hasRole("HEAD")
        .requestMatchers("/guard/**").hasRole("GUARD")
        .requestMatchers("/admin/**").hasRole("ADMIN")
        .anyRequest().authenticated())
      .formLogin(f -> f.loginPage("/login").loginProcessingUrl("/login").successHandler((req,res,auth) -> {
          String home = auth.getAuthorities().stream().map(g -> g.getAuthority().substring(5))
              .map(r -> Role.valueOf(r).home).findFirst().orElse("/login");
          res.sendRedirect(req.getContextPath() + home);
        }).failureUrl("/login?error").permitAll())
      .logout(l -> l.logoutUrl("/logout").logoutSuccessUrl("/login?logout").invalidateHttpSession(true).deleteCookies("JSESSIONID"))
      .sessionManagement(s -> s.sessionFixation().migrateSession())
      .exceptionHandling(e -> e.accessDeniedPage("/error"));
    return http.build();
  }
}
