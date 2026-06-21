package kr.co.wikibook.final_pr.common.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import kr.co.wikibook.final_pr.common.auth.CurrentUserContext;
import kr.co.wikibook.final_pr.user.domain.User;
import kr.co.wikibook.final_pr.user.repository.UserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@ConditionalOnProperty(name = "app.security.dev-header-fallback", havingValue = "true")
@Order(2)
public class DevHeaderAuthenticationFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public DevHeaderAuthenticationFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (request.getAttribute(CurrentUserContext.CURRENT_USER_ATTRIBUTE) == null) {
            String userIdHeader = request.getHeader("X-USER-ID");
            if (userIdHeader != null && !userIdHeader.isBlank()) {
                try {
                    Long userId = Long.valueOf(userIdHeader);
                    User user = userRepository.findById(userId).orElse(null);
                    if (user != null) {
                        request.setAttribute(
                                CurrentUserContext.CURRENT_USER_ATTRIBUTE,
                                new AuthenticatedUser(
                                        user.getId(),
                                        user.getEmail(),
                                        user.getNickname(),
                                        user.getRole().name()
                                )
                        );
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore invalid dev header values so public endpoints still work.
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
