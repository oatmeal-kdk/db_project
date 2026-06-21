package kr.co.wikibook.final_pr.team.dto;

public record TeamMemberAddRequest(
        Long userId,
        String email
) {
}
