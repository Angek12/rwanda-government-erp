package rw.gov.erp.service;

import rw.gov.erp.dto.request.DeductionRequest;
import rw.gov.erp.dto.response.DeductionResponse;

import java.util.List;

public interface DeductionService {
    DeductionResponse createDeduction(DeductionRequest request);
    DeductionResponse getDeductionById(Long id);
    List<DeductionResponse> getAllDeductions();
    DeductionResponse updateDeduction(Long id, DeductionRequest request);
    void deleteDeduction(Long id);
}
