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
@Transactional(readOnly = true)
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
    @Transactional
    public UserResponse createUser(UserRequest userRequest) {
        if (userRequest == null || userRequest.name() == null || userRequest.name().isBlank()) {
            throw new IllegalArgumentException("Ім'я користувача не може бути порожнім");
        }
        User saved = userRepository.save(userMapper.toEntity(userRequest));
        return userMapper.toResponse(saved);
    }

    @Override
    public UserResponse getUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID користувача не може бути порожнім");
        }
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new NoSuchResourceException("Користувача не знайдено"));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long userId, UserRequest userRequest) {
        if (userId == null || userRequest == null || userRequest.name() == null || userRequest.name().isBlank()) {
            throw new IllegalArgumentException("Ім'я чи ID користувача не може бути порожнім");
        }
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new NoSuchResourceException("Користувача не знайдено"));
        user.setName(userRequest.name());
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUserById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID користувача не може бути порожнім");
        }
        User user = userRepository.findByIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new NoSuchResourceException("Користувача не знайдено"));
        queuePlaceRepository.deleteAllByUserId(userId);
        user.setActive(false);
        userRepository.save(user);
    }

    @Override
    public List<UserResponse> getAllActiveUsers() {
        return userRepository.findAllByIsActiveTrueOrderByIdAsc().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    public List<UserResponse> searchUsersByName(String namePart) {
        if (namePart == null || namePart.isBlank()) {
            return getAllActiveUsers();
        }
        return userRepository.searchActiveByName(namePart.trim()).stream()
                .map(userMapper::toResponse)
                .toList();
    }
}
