package kr.co.wikibook.final_pr.team.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import kr.co.wikibook.final_pr.common.auth.CurrentUserContext;
import kr.co.wikibook.final_pr.team.dto.TeamCreateRequest;
import kr.co.wikibook.final_pr.team.dto.TeamMemberAddRequest;
import kr.co.wikibook.final_pr.team.dto.TeamResponse;
import kr.co.wikibook.final_pr.team.service.TeamService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;
    private final CurrentUserContext currentUserContext;

    public TeamController(TeamService teamService, CurrentUserContext currentUserContext) {
        this.teamService = teamService;
        this.currentUserContext = currentUserContext;
    }

    @PostMapping
    public ResponseEntity<TeamResponse> create(@Valid @RequestBody TeamCreateRequest request) {
        TeamResponse response = teamService.create(currentUserContext.getCurrentUserId(), request);
        return ResponseEntity.created(URI.create("/api/teams/" + response.id()))
                .body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<TeamResponse>> findMyTeams() {
        return ResponseEntity.ok(teamService.findMyTeams(currentUserContext.getCurrentUserId()));
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<TeamResponse> findById(@PathVariable Long teamId) {
        return ResponseEntity.ok(teamService.findById(teamId));
    }

    @PostMapping("/{teamId}/members")
    public ResponseEntity<TeamResponse> addMember(@PathVariable Long teamId, @Valid @RequestBody TeamMemberAddRequest request) {
        return ResponseEntity.ok(teamService.addMember(currentUserContext.getCurrentUserId(), teamId, request));
    }

    @DeleteMapping("/{teamId}/members/{userId}")
    public ResponseEntity<TeamResponse> removeMember(@PathVariable Long teamId, @PathVariable Long userId) {
        return ResponseEntity.ok(teamService.removeMember(currentUserContext.getCurrentUserId(), teamId, userId));
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> delete(@PathVariable Long teamId) {
        teamService.delete(currentUserContext.getCurrentUserId(), teamId);
        return ResponseEntity.noContent().build();
    }
}
