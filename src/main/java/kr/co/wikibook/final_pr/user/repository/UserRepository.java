package kr.co.wikibook.final_pr.user.repository;

import java.util.Optional;
import kr.co.wikibook.final_pr.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}
