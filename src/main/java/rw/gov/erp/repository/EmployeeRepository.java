package rw.gov.erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.gov.erp.entity.Employee;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByCode(String code);
    boolean existsByEmail(String email);
    boolean existsByMobile(String mobile);
    boolean existsByCode(String code);
}
