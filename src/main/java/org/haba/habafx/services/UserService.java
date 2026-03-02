package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateUserRequest;
import org.haba.habafx.dto.requests.UpdateUserRequest;
import org.haba.habafx.dto.responses.RoleResponse;
import org.haba.habafx.dto.responses.UserResponse;
import org.haba.habafx.entities.Role;
import org.haba.habafx.entities.User;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.RoleRepository;
import org.haba.habafx.repositories.UserRepository;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository,
                      RoleRepository roleRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return mapToResponse(user);
    }

    public UserResponse createUser(CreateUserRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ValidationException("Email already exists: " + request.getEmail());
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setIsSuperAdmin(request.getIsSuperAdmin() != null ? request.getIsSuperAdmin() : false);
        user.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        // Assign roles if provided
        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            Set<Role> roles = request.getRoleIds().stream()
                    .map(roleId -> roleRepository.findById(roleId)
                            .orElseThrow(() -> new ResourceNotFoundException("Role", roleId)))
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        }

        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    public UserResponse updateUser(Integer id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        // Prevent modifying super admin unless current user is super admin
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        if (Boolean.TRUE.equals(user.getIsSuperAdmin()) && 
            (currentUserId == null || !currentUserId.equals(user.getId()))) {
            // Check if current user is super admin
            User currentUser = userRepository.findById(currentUserId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", currentUserId));
            if (!Boolean.TRUE.equals(currentUser.getIsSuperAdmin())) {
                throw new ValidationException("Cannot modify super admin user");
            }
        }

        // Update fields if provided
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            // Check if new email already exists
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ValidationException("Email already exists: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        if (request.getIsActive() != null) {
            user.setIsActive(request.getIsActive());
        }

        User updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    public void deleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        // Prevent deleting super admin
        if (Boolean.TRUE.equals(user.getIsSuperAdmin())) {
            throw new ValidationException("Cannot delete super admin user");
        }

        userRepository.delete(user);
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setIsSuperAdmin(user.getIsSuperAdmin());
        response.setIsActive(user.getIsActive());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());

        // Map roles
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            Set<RoleResponse> roleResponses = user.getRoles().stream()
                    .map(this::mapRoleToResponse)
                    .collect(Collectors.toSet());
            response.setRoles(roleResponses);
        } else {
            response.setRoles(new HashSet<>());
        }

        return response;
    }

    private RoleResponse mapRoleToResponse(Role role) {
        RoleResponse roleResponse = new RoleResponse();
        roleResponse.setId(role.getId());
        roleResponse.setName(role.getName());
        roleResponse.setDescription(role.getDescription());
        roleResponse.setIsSystem(role.getIsSystem());
        roleResponse.setIsActive(role.getIsActive());
        roleResponse.setCreatedAt(role.getCreatedAt());
        roleResponse.setUpdatedAt(role.getUpdatedAt());
        // Note: We're not including permissions in the user's role response to avoid circular references
        return roleResponse;
    }
}
