package com.example.digital_queue.service;

import com.example.digital_queue.dto.user.UserRequest;
import com.example.digital_queue.dto.user.UserResponse;
import com.example.digital_queue.entity.User;
import com.example.digital_queue.exception.NoSuchResourceException;
import com.example.digital_queue.mapper.UserMapper;
import com.example.digital_queue.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserResponse createUser(UserRequest userRequest) {
        if(userRequest == null || userRequest.name() == null || userRequest.name().isBlank()){
            throw new IllegalArgumentException("Ім'я користувача не може бути порожнім");
        }
        User user = userMapper.toEntity(userRequest);
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID користувача не може бути порожнім");
        }
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse updateUser(Long userId, UserRequest userRequest) {
        if(userId == null || userRequest == null || userRequest.name() == null || userRequest.name().isBlank()){
            throw new IllegalArgumentException("Ім'я чи ID користувача не може бути порожнім");
        }
        User oldUser = userRepository.findById(userId);
        if(oldUser == null){throw new NoSuchResourceException("Користувача не знайдено");}
        oldUser.setName(userRequest.name());
        User savedUser = userRepository.save(oldUser);
        return userMapper.toResponse(savedUser);
    }

    @Override
    public void deleteUserById(Long userId) {
        if(userId == null){
            throw new IllegalArgumentException("ID користувача не може бути порожнім");
        }
        User user = userRepository.findById(userId);
        if(user == null){throw new NoSuchResourceException("Користувача не знайдено");}
        userRepository.deleteById(userId);
    }

    @Override
    public List<UserResponse> getAllActiveUsers() {
        List<UserResponse> responses = new ArrayList<>();
        for (User user : userRepository.findAllActive()) {
            responses.add(userMapper.toResponse(user));
        }
        return responses;
    }
}
