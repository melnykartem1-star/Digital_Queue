package com.example.digital_queue.service;

import com.example.digital_queue.dto.user.UserRequest;
import com.example.digital_queue.dto.user.UserResponse;
import com.example.digital_queue.entity.User;
import com.example.digital_queue.exception.NoSuchResourceException;
import com.example.digital_queue.mapper.UserMapper;
import com.example.digital_queue.repository.QueuePlaceRepository;
import com.example.digital_queue.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final QueuePlaceRepository queuePlaceRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository,
                           QueuePlaceRepository queuePlaceRepository,
                           UserMapper userMapper) {
        this.userRepository = userRepository;
        this.queuePlaceRepository = queuePlaceRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserResponse createUser(UserRequest userRequest) {
        if (userRequest == null || userRequest.name() == null || userRequest.name().isBlank()) {
            throw new IllegalArgumentException("Ім'я користувача не може бути порожнім");
        }
        User user = userMapper.toEntity(userRequest);
        Long generatedId = userRepository.create(user);
        user.setId(generatedId);
        return userMapper.toResponse(user);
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
        if (userId == null || userRequest == null || userRequest.name() == null || userRequest.name().isBlank()) {
            throw new IllegalArgumentException("Ім'я чи ID користувача не може бути порожнім");
        }
        User oldUser = userRepository.findById(userId);
        if (oldUser == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }
        oldUser.setName(userRequest.name());
        userRepository.update(oldUser);
        return userMapper.toResponse(oldUser);
    }

    @Override
    @Transactional
    public void deleteUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID користувача не може бути порожнім");
        }
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new NoSuchResourceException("Користувача не знайдено");
        }
        queuePlaceRepository.deleteAllByUserId(userId);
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

    @Override
    public List<UserResponse> searchUsersByName(String namePart) {
        if (namePart == null || namePart.isBlank()) {
            return getAllActiveUsers();
        }
        return userRepository.searchByName(namePart).stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
