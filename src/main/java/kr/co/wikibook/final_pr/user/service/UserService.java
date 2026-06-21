package kr.co.wikibook.final_pr.user.service;

import kr.co.wikibook.final_pr.user.domain.User;
import kr.co.wikibook.final_pr.user.domain.UserRole;
import kr.co.wikibook.final_pr.user.dto.RegisterRequest;
import kr.co.wikibook.final_pr.user.dto.UserResponse;
import kr.co.wikibook.final_pr.user.exception.DuplicateEmailException;
import kr.co.wikibook.final_pr.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User user = User.create(request.email(), encodedPassword, request.nickname(), UserRole.USER);

        return UserResponse.from(userRepository.save(user));
    }
}
