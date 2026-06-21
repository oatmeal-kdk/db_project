package kr.co.wikibook.final_pr.team.repository;

import java.util.List;
import java.util.Optional;
import kr.co.wikibook.final_pr.team.domain.Team;
import kr.co.wikibook.final_pr.team.domain.TeamMember;
import kr.co.wikibook.final_pr.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {

    boolean existsByTeamAndUser(Team team, User user);

    long countByTeam(Team team);

    List<TeamMember> findByTeam(Team team);

    Optional<TeamMember> findByTeamAndUser(Team team, User user);

    List<TeamMember> findByUser(User user);
}
