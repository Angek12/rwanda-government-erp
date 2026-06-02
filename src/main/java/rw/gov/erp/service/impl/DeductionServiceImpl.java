package rw.gov.erp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.gov.erp.dto.request.DeductionRequest;
import rw.gov.erp.dto.response.DeductionResponse;
import rw.gov.erp.entity.Deduction;
import rw.gov.erp.exception.ConflictException;
import rw.gov.erp.exception.ResourceNotFoundException;
import rw.gov.erp.repository.DeductionRepository;
import rw.gov.erp.service.DeductionService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DeductionServiceImpl implements DeductionService {

    private final DeductionRepository deductionRepository;

    @Override
    public DeductionResponse createDeduction(DeductionRequest request) {
        if (deductionRepository.existsByDeductionNameIgnoreCase(request.getDeductionName())) {
            throw new ConflictException(
                    "A deduction with name '" + request.getDeductionName() + "' already exists");
        }

        Deduction deduction = Deduction.builder()
                .deductionName(request.getDeductionName())
                .percentage(request.getPercentage())
                .build();

        Deduction saved = deductionRepository.save(deduction);
        log.info("Deduction '{}' created with {}%", request.getDeductionName(), request.getPercentage());
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DeductionResponse getDeductionById(Long id) {
        return mapToResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeductionResponse> getAllDeductions() {
        return deductionRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DeductionResponse updateDeduction(Long id, DeductionRequest request) {
        Deduction deduction = findById(id);

        if (!deduction.getDeductionName().equalsIgnoreCase(request.getDeductionName()) &&
                deductionRepository.existsByDeductionNameIgnoreCase(request.getDeductionName())) {
            throw new ConflictException(
                    "A deduction with name '" + request.getDeductionName() + "' already exists");
        }

        deduction.setDeductionName(request.getDeductionName());
        deduction.setPercentage(request.getPercentage());
        Deduction updated = deductionRepository.save(deduction);
        log.info("Deduction {} updated: name='{}', percentage={}%", id,
                request.getDeductionName(), request.getPercentage());
        return mapToResponse(updated);
    }

    @Override
    public void deleteDeduction(Long id) {
        Deduction deduction = findById(id);
        deductionRepository.delete(deduction);
        log.info("Deduction {} ('{}') deleted", id, deduction.getDeductionName());
    }

    private Deduction findById(Long id) {
        return deductionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deduction", "id", id));
    }

    private DeductionResponse mapToResponse(Deduction deduction) {
        return DeductionResponse.builder()
                .id(deduction.getId())
                .deductionName(deduction.getDeductionName())
                .percentage(deduction.getPercentage())
                .createdAt(deduction.getCreatedAt())
                .updatedAt(deduction.getUpdatedAt())
                .build();
    }
}
