package kr.co.wikibook.final_pr.user.service;

import kr.co.wikibook.final_pr.common.auth.CurrentUserContext;
import kr.co.wikibook.final_pr.common.auth.JwtTokenProvider;
import kr.co.wikibook.final_pr.user.domain.User;
import kr.co.wikibook.final_pr.user.dto.AuthResponse;
import kr.co.wikibook.final_pr.user.dto.LoginRequest;
import kr.co.wikibook.final_pr.user.dto.UserResponse;
import kr.co.wikibook.final_pr.user.exception.InvalidCredentialsException;
import kr.co.wikibook.final_pr.user.exception.UserNotFoundException;
import kr.co.wikibook.final_pr.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final CurrentUserContext currentUserContext;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            CurrentUserContext currentUserContext
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.currentUserContext = currentUserContext;
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = jwtTokenProvider.createAccessToken(user);
        return new AuthResponse(accessToken, UserResponse.from(user));
    }

    public UserResponse me() {
        return UserResponse.from(getCurrentUser());
    }

    private User getCurrentUser() {
        Long currentUserId = currentUserContext.getCurrentUserId();
        return userRepository.findById(currentUserId)
                .orElseThrow(() -> new UserNotFoundException(currentUserId));
    }
}
