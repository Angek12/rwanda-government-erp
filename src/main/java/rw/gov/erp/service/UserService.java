package rw.gov.erp.service;

import rw.gov.erp.dto.request.CreateUserRequest;
import rw.gov.erp.dto.request.UpdateUserRoleRequest;
import rw.gov.erp.dto.request.UpdateUserStatusRequest;
import rw.gov.erp.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(CreateUserRequest request);
    UserResponse getUserById(Long id);
    List<UserResponse> getAllUsers();
    UserResponse updateUserRole(Long id, UpdateUserRoleRequest request);
    UserResponse updateUserStatus(Long id, UpdateUserStatusRequest request);
}
