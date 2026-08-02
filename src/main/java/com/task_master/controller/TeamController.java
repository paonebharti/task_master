package com.task_master.controller;

import com.task_master.dto.TeamDtos.*;
import com.task_master.entity.User;
import com.task_master.service.TeamService;
import com.task_master.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<TeamResponse> create(@AuthenticationPrincipal UserDetails principal,
                                                @Valid @RequestBody CreateTeamRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED).body(teamService.createTeam(user, request));
    }

    @GetMapping
    public List<TeamResponse> myTeams(@AuthenticationPrincipal UserDetails principal) {
        User user = userService.getByEmail(principal.getUsername());
        return teamService.getMyTeams(user);
    }

    @GetMapping("/{teamId}")
    public TeamResponse get(@AuthenticationPrincipal UserDetails principal, @PathVariable Long teamId) {
        User user = userService.getByEmail(principal.getUsername());
        return teamService.getTeam(user, teamId);
    }

    @PostMapping("/{teamId}/members")
    public TeamResponse addMember(@AuthenticationPrincipal UserDetails principal,
                                   @PathVariable Long teamId,
                                   @Valid @RequestBody AddMemberRequest request) {
        User user = userService.getByEmail(principal.getUsername());
        return teamService.addMember(user, teamId, request);
    }
}
