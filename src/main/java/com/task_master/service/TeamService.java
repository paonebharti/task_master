package com.task_master.service;

import com.task_master.dto.TeamDtos.*;
import com.task_master.entity.Team;
import com.task_master.entity.TeamMember;
import com.task_master.entity.TeamRole;
import com.task_master.entity.User;
import com.task_master.exception.AccessDeniedCustomException;
import com.task_master.exception.BadRequestException;
import com.task_master.exception.ResourceNotFoundException;
import com.task_master.repository.TeamMemberRepository;
import com.task_master.repository.TeamRepository;
import com.task_master.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;

    public TeamResponse createTeam(User owner, CreateTeamRequest request) {
        Team team = Team.builder().name(request.name()).owner(owner).build();
        team = teamRepository.save(team);

        TeamMember membership = TeamMember.builder().team(team).user(owner).role(TeamRole.OWNER).build();
        teamMemberRepository.save(membership);

        return toResponse(team);
    }

    public List<TeamResponse> getMyTeams(User user) {
        return teamMemberRepository.findByUser(user).stream()
                .map(tm -> toResponse(tm.getTeam()))
                .toList();
    }

    public TeamResponse getTeam(User requester, Long teamId) {
        Team team = findTeam(teamId);
        requireMember(team, requester);
        return toResponse(team);
    }

    public TeamResponse addMember(User requester, Long teamId, AddMemberRequest request) {
        Team team = findTeam(teamId);
        requireOwner(team, requester);

        User newMember = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("No user with that email"));

        if (teamMemberRepository.existsByTeamAndUser(team, newMember)) {
            throw new BadRequestException("User is already a team member");
        }

        TeamMember membership = TeamMember.builder().team(team).user(newMember).role(TeamRole.MEMBER).build();
        teamMemberRepository.save(membership);

        return toResponse(team);
    }

    public Team findTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found"));
    }

    public void requireMember(Team team, User user) {
        if (!teamMemberRepository.existsByTeamAndUser(team, user)) {
            throw new AccessDeniedCustomException("You are not a member of this team");
        }
    }

    public void requireOwner(Team team, User user) {
        TeamMember membership = teamMemberRepository.findByTeamAndUser(team, user)
                .orElseThrow(() -> new AccessDeniedCustomException("You are not a member of this team"));
        if (membership.getRole() != TeamRole.OWNER) {
            throw new AccessDeniedCustomException("Only the team owner can perform this action");
        }
    }

    private TeamResponse toResponse(Team team) {
        List<TeamMemberResponse> members = teamMemberRepository.findByTeam(team).stream()
                .map(tm -> new TeamMemberResponse(tm.getUser().getId(), tm.getUser().getName(), tm.getUser().getEmail(), tm.getRole()))
                .toList();

        return new TeamResponse(team.getId(), team.getName(), team.getOwner().getId(), team.getCreatedAt(), members);
    }
}
