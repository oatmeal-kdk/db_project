package kr.co.wikibook.final_pr.common.auth;

import java.util.Collection;

public record AuthenticatedUser(
        Long id,
        String email,
        String nickname,
        String role
) {
}
