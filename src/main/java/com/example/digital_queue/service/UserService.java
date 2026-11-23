package com.example.digital_queue.service;

import com.example.digital_queue.dto.UserRequest;
import com.example.digital_queue.dto.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse createUser(UserRequest userRequest);
    UserResponse updateUser(Long userId, UserRequest userRequest);
    void deleteUserById(Long userId);
    List<UserResponse> getAllActiveUsers();

}
