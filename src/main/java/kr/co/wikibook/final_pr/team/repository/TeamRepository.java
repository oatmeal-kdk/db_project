package kr.co.wikibook.final_pr.team.repository;

import java.util.List;
import java.util.Optional;
import kr.co.wikibook.final_pr.team.domain.Team;
import kr.co.wikibook.final_pr.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {

    boolean existsByName(String name);

    Optional<Team> findByName(String name);

    List<Team> findByCaptain(User captain);
}
