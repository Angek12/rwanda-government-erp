package rw.gov.erp.service;

import rw.gov.erp.dto.request.PayrollRequest;
import rw.gov.erp.dto.response.PayslipResponse;

import java.util.List;

public interface PayrollService {
    List<PayslipResponse> processPayroll(PayrollRequest request);
    List<PayslipResponse> approvePayroll(Integer month, Integer year);
    List<PayslipResponse> getAllPayslips();
    List<PayslipResponse> getPayslipsByMonthAndYear(Integer month, Integer year);
    List<PayslipResponse> getPayslipsByEmployee(Long employeeId);
    PayslipResponse getPayslipById(Long id);
    List<PayslipResponse> getPendingPayslipsByEmployee(Long employeeId);
}
