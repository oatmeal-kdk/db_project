package kr.co.wikibook.final_pr.user.dto;

import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.user.domain.User;
import kr.co.wikibook.final_pr.user.domain.UserRole;

public record UserResponse(
        Long id,
        String email,
        String nickname,
        UserRole role,
        LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
