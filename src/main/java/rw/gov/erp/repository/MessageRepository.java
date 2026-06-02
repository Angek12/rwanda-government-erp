package rw.gov.erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.gov.erp.entity.Message;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByEmployeeIdOrderBySentAtDesc(Long employeeId);
    List<Message> findByMonthAndYear(Integer month, Integer year);
}
