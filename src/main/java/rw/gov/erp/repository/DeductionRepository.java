package rw.gov.erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.gov.erp.entity.Deduction;
import java.util.Optional;

@Repository
public interface DeductionRepository extends JpaRepository<Deduction, Long> {
    Optional<Deduction> findByDeductionNameIgnoreCase(String deductionName);
    boolean existsByDeductionNameIgnoreCase(String deductionName);
}
