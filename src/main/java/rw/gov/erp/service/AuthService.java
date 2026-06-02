package rw.gov.erp.service;

import rw.gov.erp.dto.request.LoginRequest;
import rw.gov.erp.dto.response.AuthResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
}
