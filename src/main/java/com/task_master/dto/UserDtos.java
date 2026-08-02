package com.task_master.dto;

import jakarta.validation.constraints.NotBlank;

public class UserDtos {

    public record UserResponse(Long id, String name, String email) {}

    public record UpdateProfileRequest(@NotBlank String name) {}
}
