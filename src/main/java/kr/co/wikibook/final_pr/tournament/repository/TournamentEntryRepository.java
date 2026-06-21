package kr.co.wikibook.final_pr.tournament.repository;

import java.util.List;
import java.util.Optional;
import kr.co.wikibook.final_pr.team.domain.Team;
import kr.co.wikibook.final_pr.tournament.domain.Tournament;
import kr.co.wikibook.final_pr.tournament.domain.TournamentEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TournamentEntryRepository extends JpaRepository<TournamentEntry, Long> {

    boolean existsByTournamentAndTeam(Tournament tournament, Team team);

    long countByTournament(Tournament tournament);

    List<TournamentEntry> findByTournament(Tournament tournament);

    List<TournamentEntry> findByTeam(Team team);

    Optional<TournamentEntry> findByTournamentAndTeam(Tournament tournament, Team team);
}
