package kr.co.wikibook.final_pr.tournament.service;

import java.util.List;
import kr.co.wikibook.final_pr.tournament.domain.Tournament;
import kr.co.wikibook.final_pr.tournament.dto.TournamentCreateRequest;
import kr.co.wikibook.final_pr.tournament.dto.TournamentResponse;
import kr.co.wikibook.final_pr.tournament.dto.TournamentUpdateRequest;
import kr.co.wikibook.final_pr.tournament.exception.TournamentAccessDeniedException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentNotFoundException;
import kr.co.wikibook.final_pr.tournament.repository.TournamentRepository;
import kr.co.wikibook.final_pr.user.domain.User;
import kr.co.wikibook.final_pr.user.exception.UserNotFoundException;
import kr.co.wikibook.final_pr.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final UserRepository userRepository;

    public TournamentService(TournamentRepository tournamentRepository, UserRepository userRepository) {
        this.tournamentRepository = tournamentRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TournamentResponse create(Long currentUserId, TournamentCreateRequest request) {
        User creator = getCurrentUser(currentUserId);
        Tournament tournament = Tournament.create(
                request.title(),
                request.game(),
                request.description(),
                request.maxParticipants(),
                request.teamSizeOrDefault(),
                request.maxTeamsOrDefault(),
                request.startTime(),
                request.statusOrDefault(),
                creator
        );

        return TournamentResponse.from(tournamentRepository.save(tournament));
    }

    public List<TournamentResponse> findAll() {
        return tournamentRepository.findAll()
                .stream()
                .map(TournamentResponse::from)
                .toList();
    }

    public TournamentResponse findById(Long id) {
        return TournamentResponse.from(getTournament(id));
    }

    @Transactional
    public TournamentResponse update(Long currentUserId, Long id, TournamentUpdateRequest request) {
        Tournament tournament = getTournament(id);
        validateCreator(tournament, currentUserId);
        tournament.update(
                request.title(),
                request.game(),
                request.description(),
                request.maxParticipants(),
                request.teamSizeOrDefault(),
                request.maxTeamsOrDefault(),
                request.startTime(),
                request.status()
        );

        return TournamentResponse.from(tournament);
    }

    @Transactional
    public void delete(Long currentUserId, Long id) {
        Tournament tournament = getTournament(id);
        validateCreator(tournament, currentUserId);
        tournamentRepository.delete(tournament);
    }

    private Tournament getTournament(Long id) {
        return tournamentRepository.findById(id)
                .orElseThrow(() -> new TournamentNotFoundException(id));
    }

    private User getCurrentUser(Long currentUserId) {
        return userRepository.findById(currentUserId)
                .orElseThrow(() -> new UserNotFoundException(currentUserId));
    }

    private void validateCreator(Tournament tournament, Long currentUserId) {
        if (!tournament.getCreator().getId().equals(currentUserId)) {
            throw new TournamentAccessDeniedException(tournament.getId(), currentUserId);
        }
    }
}
