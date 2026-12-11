package edu.panpacific.supplies.repository;
import edu.panpacific.supplies.model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface DepartmentRepository extends JpaRepository<Department,Integer> { Optional<Department> findByName(String n); }
