package rw.gov.erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import rw.gov.erp.entity.Employee;
import rw.gov.erp.entity.Employment;
import rw.gov.erp.enums.EmployeeStatus;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmploymentRepository extends JpaRepository<Employment, Long> {
    Optional<Employment> findByEmployee(Employee employee);
    Optional<Employment> findByEmployeeId(Long employeeId);
    boolean existsByEmployeeId(Long employeeId);
    List<Employment> findByStatus(EmployeeStatus status);

    @Query("SELECT em FROM Employment em JOIN FETCH em.employee WHERE em.status = :status")
    List<Employment> findActiveEmploymentsWithEmployee(EmployeeStatus status);
}
