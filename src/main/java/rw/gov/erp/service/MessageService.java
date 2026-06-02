package rw.gov.erp.service;

import rw.gov.erp.dto.response.MessageResponse;

import java.util.List;

public interface MessageService {
    List<MessageResponse> getMessagesByEmployee(Long employeeId);
    List<MessageResponse> getMessagesByMonthAndYear(Integer month, Integer year);
    List<MessageResponse> getAllMessages();
}
