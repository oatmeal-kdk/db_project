package kr.co.wikibook.final_pr.user.dto;

public record AuthResponse(
        String accessToken,
        UserResponse user
) {
}
