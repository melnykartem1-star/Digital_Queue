package com.example.digital_queue.repository;

import com.example.digital_queue.entity.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Repository
public class InMemoryUserRepository implements UserRepository{

    private final HashMap<Long, User> userTable = new HashMap<>();
    private Long id = 0L;

    @Override
    public User save(User user) {
        if (user.getId() == null){
            user.setId(++id);
        }
        userTable.put(user.getId(), user);
        return user;
    }

    @Override
    public User findById(Long id) {
        User user;
        if((user = userTable.get(id)) != null && user.isActive()){
            return user;
        }
        return null;
    }

    @Override
    public void deleteById(Long id) {
        User user;
        if((user = findById(id)) != null){
            user.setActive(false);
        }
    }

    @Override
    public List<User> findAllActive() {
        List<User> activeUsers = new ArrayList<>();
        for (User user : userTable.values()) {
            if (user.isActive()) {
                activeUsers.add(user);
            }
        }
        return activeUsers;
    }
}
