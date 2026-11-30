package com.example.ecommerce.service;
import com.example.ecommerce.dto.*;
import com.example.ecommerce.entity.User;

import java.util.List;
public interface UserService {
    User getCurrentUser();
    UserResponse getMyProfile();
    UserResponse updateMyProfile(UserUpdateRequest request);
    void changePassword(ChangePasswordRequest request);
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse updateUserRole(Long id, RoleUpdateRequest request);
    UserResponse toggleUserStatus(Long id);
}
