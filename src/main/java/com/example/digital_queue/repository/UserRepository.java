package com.example.digital_queue.repository;

import com.example.digital_queue.entity.User;

import java.util.List;

public interface UserRepository {

    User save(User user);
    User findById(Long id);
    void deleteById(Long id);
    List<User> findAllActive();

}
