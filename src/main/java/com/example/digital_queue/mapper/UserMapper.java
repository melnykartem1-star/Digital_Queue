package com.example.digital_queue.mapper;

import com.example.digital_queue.dto.user.UserRequest;
import com.example.digital_queue.dto.user.UserResponse;
import com.example.digital_queue.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequest request){
        if(request == null){
            return null;
        }
        return new User(request.name());
    }

    public UserResponse toResponse(User user){
        if(user == null){
            return null;
        }
        return new UserResponse(user.getName(), user.getId());
    }

}
