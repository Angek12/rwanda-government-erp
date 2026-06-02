package rw.gov.erp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.gov.erp.dto.response.MessageResponse;
import rw.gov.erp.entity.Message;
import rw.gov.erp.repository.EmployeeRepository;
import rw.gov.erp.repository.MessageRepository;
import rw.gov.erp.exception.ResourceNotFoundException;
import rw.gov.erp.service.MessageService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public List<MessageResponse> getMessagesByEmployee(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee", "id", employeeId);
        }
        return messageRepository.findByEmployeeIdOrderBySentAtDesc(employeeId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageResponse> getMessagesByMonthAndYear(Integer month, Integer year) {
        return messageRepository.findByMonthAndYear(month, year).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MessageResponse> getAllMessages() {
        return messageRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private MessageResponse mapToResponse(Message message) {
        return MessageResponse.builder()
                .id(message.getId())
                .employeeId(message.getEmployee().getId())
                .employeeCode(message.getEmployee().getCode())
                .employeeName(message.getEmployee().getFirstName() + " " + message.getEmployee().getLastName())
                .message(message.getMessage())
                .month(message.getMonth())
                .year(message.getYear())
                .sentAt(message.getSentAt())
                .build();
    }
}
