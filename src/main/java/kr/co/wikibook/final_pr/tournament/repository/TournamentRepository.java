package kr.co.wikibook.final_pr.tournament.repository;

import java.util.Optional;
import kr.co.wikibook.final_pr.tournament.domain.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {

    boolean existsByTitle(String title);

    Optional<Tournament> findByTitle(String title);
}
