package com.example.digital_queue.service;

import com.example.digital_queue.dto.user.UserRequest;
import com.example.digital_queue.dto.user.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest userRequest);
    UserResponse getUserById(Long userId);
    UserResponse updateUser(Long userId, UserRequest userRequest);
    void deleteUserById(Long userId);
    List<UserResponse> getAllActiveUsers();
    List<UserResponse> searchUsersByName(String namePart);
}