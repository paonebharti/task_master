package com.task_master.service;

import com.task_master.dto.UserDtos.*;
import com.task_master.entity.User;
import com.task_master.exception.ResourceNotFoundException;
import com.task_master.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public UserResponse getProfile(User user) {
        return toResponse(user);
    }

    public UserResponse updateProfile(User user, UpdateProfileRequest request) {
        user.setName(request.name());
        user = userRepository.save(user);
        return toResponse(user);
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail());
    }
}
