package kr.co.wikibook.final_pr.team.service;

import java.util.List;
import kr.co.wikibook.final_pr.team.domain.Team;
import kr.co.wikibook.final_pr.team.domain.TeamMember;
import kr.co.wikibook.final_pr.team.domain.TeamMemberRole;
import kr.co.wikibook.final_pr.team.dto.TeamCreateRequest;
import kr.co.wikibook.final_pr.team.dto.TeamMemberAddRequest;
import kr.co.wikibook.final_pr.team.dto.TeamResponse;
import kr.co.wikibook.final_pr.team.exception.AlreadyTeamMemberException;
import kr.co.wikibook.final_pr.team.exception.DuplicateTeamNameException;
import kr.co.wikibook.final_pr.team.exception.TeamAccessDeniedException;
import kr.co.wikibook.final_pr.team.exception.TeamMemberNotFoundException;
import kr.co.wikibook.final_pr.team.exception.TeamNotFoundException;
import kr.co.wikibook.final_pr.team.repository.TeamMemberRepository;
import kr.co.wikibook.final_pr.team.repository.TeamRepository;
import kr.co.wikibook.final_pr.tournament.repository.TournamentEntryRepository;
import kr.co.wikibook.final_pr.user.domain.User;
import kr.co.wikibook.final_pr.user.exception.UserNotFoundException;
import kr.co.wikibook.final_pr.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TournamentEntryRepository tournamentEntryRepository;
    private final UserRepository userRepository;

    public TeamService(
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository,
            TournamentEntryRepository tournamentEntryRepository,
            UserRepository userRepository
    ) {
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
        this.tournamentEntryRepository = tournamentEntryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TeamResponse create(Long currentUserId, TeamCreateRequest request) {
        if (teamRepository.existsByName(request.name())) {
            throw new DuplicateTeamNameException(request.name());
        }

        User captain = getUser(currentUserId);
        Team team = teamRepository.save(Team.create(request.name(), request.game(), captain));
        teamMemberRepository.save(TeamMember.create(team, captain, TeamMemberRole.CAPTAIN));

        return toResponse(team);
    }

    public List<TeamResponse> findMyTeams(Long currentUserId) {
        User user = getUser(currentUserId);
        return teamMemberRepository.findByUser(user)
                .stream()
                .map(TeamMember::getTeam)
                .distinct()
                .map(this::toResponse)
                .toList();
    }

    public TeamResponse findById(Long teamId) {
        return toResponse(getTeam(teamId));
    }

    @Transactional
    public TeamResponse addMember(Long currentUserId, Long teamId, TeamMemberAddRequest request) {
        Team team = getTeam(teamId);
        validateCaptain(team, currentUserId);

        User user = getTargetUser(request);
        if (teamMemberRepository.existsByTeamAndUser(team, user)) {
            throw new AlreadyTeamMemberException(teamId, user.getId());
        }

        teamMemberRepository.save(TeamMember.create(team, user, TeamMemberRole.MEMBER));
        return toResponse(team);
    }

    @Transactional
    public TeamResponse removeMember(Long currentUserId, Long teamId, Long userId) {
        Team team = getTeam(teamId);
        validateCaptain(team, currentUserId);
        if (team.getCaptain().getId().equals(userId)) {
            throw new TeamAccessDeniedException(teamId, currentUserId);
        }

        User user = getUser(userId);
        TeamMember member = teamMemberRepository.findByTeamAndUser(team, user)
                .orElseThrow(() -> new TeamMemberNotFoundException(teamId, userId));
        teamMemberRepository.delete(member);

        return toResponse(team);
    }

    @Transactional
    public void delete(Long currentUserId, Long teamId) {
        Team team = getTeam(teamId);
        validateCaptain(team, currentUserId);

        tournamentEntryRepository.deleteAll(tournamentEntryRepository.findByTeam(team));
        teamMemberRepository.deleteAll(teamMemberRepository.findByTeam(team));
        teamRepository.delete(team);
    }

    private TeamResponse toResponse(Team team) {
        return TeamResponse.from(team, teamMemberRepository.findByTeam(team));
    }

    private Team getTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    private User getTargetUser(TeamMemberAddRequest request) {
        if (request.userId() != null) {
            return getUser(request.userId());
        }
        if (request.email() != null && !request.email().isBlank()) {
            return userRepository.findByEmail(request.email())
                    .orElseThrow(() -> new UserNotFoundException(null));
        }
        throw new UserNotFoundException(null);
    }

    private void validateCaptain(Team team, Long currentUserId) {
        if (!team.getCaptain().getId().equals(currentUserId)) {
            throw new TeamAccessDeniedException(team.getId(), currentUserId);
        }
    }
}
