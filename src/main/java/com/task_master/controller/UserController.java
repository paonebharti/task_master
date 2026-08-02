package com.taskmaster.controller;

import com.taskmaster.dto.UserDtos.*;
import com.taskmaster.entity.User;
import com.taskmaster.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal UserDetails principal) {
        User user = userService.getByEmail(principal.getUsername());
        return userService.getProfile(user);
    }

    @PutMapping("/me")
    public UserResponse updateMe(@AuthenticationPrincipal UserDetails principal,
                                  @Valid @RequestBody UpdateProfileRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return userService.updateProfile(user, request);
    }
}
