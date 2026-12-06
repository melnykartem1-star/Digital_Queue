package com.example.digital_queue.repository;

import com.example.digital_queue.entity.User;

import java.util.List;

public interface UserRepository {
    Long create(User user);
    User findById(Long id);
    void update(User user);
    void deleteById(Long id);
    List<User> findAllActive();
    List<User> searchByName(String namePart);
}