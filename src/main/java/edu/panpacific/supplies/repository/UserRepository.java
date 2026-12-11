package edu.panpacific.supplies.repository;
import edu.panpacific.supplies.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<AppUser,Long> {
  Optional<AppUser> findByUsername(String u);
  boolean existsByUsername(String u); boolean existsByEmail(String e);
  long countByRole(Role r); long countByActive(boolean a);
}
