package com.task_master.dto;

import com.task_master.entity.TeamRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;

public class TeamDtos {

    public record CreateTeamRequest(@NotBlank String name) {}

    public record AddMemberRequest(@NotBlank @Email String email) {}

    public record TeamMemberResponse(Long userId, String name, String email, TeamRole role) {}

    public record TeamResponse(
            Long id,
            String name,
            Long ownerId,
            Instant createdAt,
            List<TeamMemberResponse> members
    ) {}
}
