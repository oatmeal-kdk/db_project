package kr.co.wikibook.final_pr.tournament.service;

import java.util.List;
import kr.co.wikibook.final_pr.team.domain.Team;
import kr.co.wikibook.final_pr.team.exception.TeamAccessDeniedException;
import kr.co.wikibook.final_pr.team.exception.TeamNotFoundException;
import kr.co.wikibook.final_pr.team.repository.TeamMemberRepository;
import kr.co.wikibook.final_pr.team.repository.TeamRepository;
import kr.co.wikibook.final_pr.tournament.domain.Tournament;
import kr.co.wikibook.final_pr.tournament.domain.TournamentEntry;
import kr.co.wikibook.final_pr.tournament.dto.TournamentEntryRequest;
import kr.co.wikibook.final_pr.tournament.dto.TournamentEntryResponse;
import kr.co.wikibook.final_pr.tournament.exception.AlreadyTournamentEntryException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentCapacityExceededException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentEntryNotFoundException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentGameMismatchException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentNotFoundException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentTeamSizeMismatchException;
import kr.co.wikibook.final_pr.tournament.repository.TournamentEntryRepository;
import kr.co.wikibook.final_pr.tournament.repository.TournamentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TournamentEntryService {

    private final TournamentRepository tournamentRepository;
    private final TournamentEntryRepository tournamentEntryRepository;
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;

    public TournamentEntryService(
            TournamentRepository tournamentRepository,
            TournamentEntryRepository tournamentEntryRepository,
            TeamRepository teamRepository,
            TeamMemberRepository teamMemberRepository
    ) {
        this.tournamentRepository = tournamentRepository;
        this.tournamentEntryRepository = tournamentEntryRepository;
        this.teamRepository = teamRepository;
        this.teamMemberRepository = teamMemberRepository;
    }

    @Transactional
    public TournamentEntryResponse enter(Long currentUserId, Long tournamentId, TournamentEntryRequest request) {
        Tournament tournament = getTournament(tournamentId);
        Team team = getTeam(request.teamId());

        validateCaptain(team, currentUserId);
        validateGame(tournament, team);
        validateTeamSize(tournament, team);
        validateDuplicateEntry(tournament, team);
        validateCapacity(tournament);

        TournamentEntry entry = tournamentEntryRepository.save(TournamentEntry.create(tournament, team));
        return TournamentEntryResponse.from(entry);
    }

    @Transactional
    public void cancel(Long currentUserId, Long tournamentId, Long teamId) {
        Tournament tournament = getTournament(tournamentId);
        Team team = getTeam(teamId);
        validateCaptain(team, currentUserId);

        TournamentEntry entry = tournamentEntryRepository.findByTournamentAndTeam(tournament, team)
                .orElseThrow(() -> new TournamentEntryNotFoundException(tournamentId, teamId));
        tournamentEntryRepository.delete(entry);
    }

    public List<TournamentEntryResponse> findByTournament(Long tournamentId) {
        Tournament tournament = getTournament(tournamentId);
        return tournamentEntryRepository.findByTournament(tournament)
                .stream()
                .map(TournamentEntryResponse::from)
                .toList();
    }

    private Tournament getTournament(Long tournamentId) {
        return tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new TournamentNotFoundException(tournamentId));
    }

    private Team getTeam(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
    }

    private void validateCaptain(Team team, Long currentUserId) {
        if (!team.getCaptain().getId().equals(currentUserId)) {
            throw new TeamAccessDeniedException(team.getId(), currentUserId);
        }
    }

    private void validateGame(Tournament tournament, Team team) {
        if (!tournament.getGame().equalsIgnoreCase(team.getGame())) {
            throw new TournamentGameMismatchException(tournament.getGame(), team.getGame());
        }
    }

    private void validateTeamSize(Tournament tournament, Team team) {
        Integer teamSize = tournament.getTeamSize();
        long memberCount = teamMemberRepository.countByTeam(team);
        if (teamSize == null || memberCount != teamSize) {
            throw new TournamentTeamSizeMismatchException(teamSize, memberCount);
        }
    }

    private void validateDuplicateEntry(Tournament tournament, Team team) {
        if (tournamentEntryRepository.existsByTournamentAndTeam(tournament, team)) {
            throw new AlreadyTournamentEntryException(tournament.getId(), team.getId());
        }
    }

    private void validateCapacity(Tournament tournament) {
        Integer maxTeams = tournament.getMaxTeams();
        if (maxTeams != null && tournamentEntryRepository.countByTournament(tournament) >= maxTeams) {
            throw new TournamentCapacityExceededException(tournament.getId(), maxTeams);
        }
    }
}
