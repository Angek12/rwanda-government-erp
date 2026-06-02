package rw.gov.erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import rw.gov.erp.entity.Payslip;
import rw.gov.erp.enums.PayslipStatus;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayslipRepository extends JpaRepository<Payslip, Long> {

    Optional<Payslip> findByEmployeeIdAndMonthAndYear(Long employeeId, Integer month, Integer year);

    boolean existsByEmployeeIdAndMonthAndYear(Long employeeId, Integer month, Integer year);

    List<Payslip> findByEmployeeId(Long employeeId);

    List<Payslip> findByEmployeeIdAndStatus(Long employeeId, PayslipStatus status);

    List<Payslip> findByMonthAndYear(Integer month, Integer year);

    List<Payslip> findByMonthAndYearAndStatus(Integer month, Integer year, PayslipStatus status);

    @Query("SELECT p FROM Payslip p JOIN FETCH p.employee WHERE p.month = :month AND p.year = :year AND p.status = :status")
    List<Payslip> findByMonthYearAndStatusWithEmployee(Integer month, Integer year, PayslipStatus status);
}
