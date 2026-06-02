package rw.gov.erp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.gov.erp.dto.request.CreateUserRequest;
import rw.gov.erp.dto.request.UpdateUserRoleRequest;
import rw.gov.erp.dto.request.UpdateUserStatusRequest;
import rw.gov.erp.dto.response.UserResponse;
import rw.gov.erp.entity.Employee;
import rw.gov.erp.entity.User;
import rw.gov.erp.enums.UserStatus;
import rw.gov.erp.exception.ConflictException;
import rw.gov.erp.exception.ResourceNotFoundException;
import rw.gov.erp.repository.EmployeeRepository;
import rw.gov.erp.repository.UserRepository;
import rw.gov.erp.service.UserService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(CreateUserRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with ID: " + request.getEmployeeId()));

        if (userRepository.existsByEmail(employee.getEmail())) {
            throw new ConflictException(
                    "A user account already exists for employee with email: " + employee.getEmail());
        }
        if (userRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new ConflictException(
                    "A user account already exists for employee ID: " + request.getEmployeeId());
        }

        User user = User.builder()
                .employee(employee)
                .email(employee.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(UserStatus.ACTIVE)
                .build();

        User saved = userRepository.save(user);
        log.info("User account created for employee {} with role {}", employee.getCode(), request.getRole());
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = findUserById(id);
        return mapToResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse updateUserRole(Long id, UpdateUserRoleRequest request) {
        User user = findUserById(id);
        user.setRole(request.getRole());
        User updated = userRepository.save(user);
        log.info("User {} role updated to {}", id, request.getRole());
        return mapToResponse(updated);
    }

    @Override
    public UserResponse updateUserStatus(Long id, UpdateUserStatusRequest request) {
        User user = findUserById(id);
        user.setStatus(request.getStatus());
        User updated = userRepository.save(user);
        log.info("User {} status updated to {}", id, request.getStatus());
        return mapToResponse(updated);
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getEmployee().getFirstName() + " " + user.getEmployee().getLastName())
                .employeeCode(user.getEmployee().getCode())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
