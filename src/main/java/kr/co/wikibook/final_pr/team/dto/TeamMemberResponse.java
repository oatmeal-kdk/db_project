package kr.co.wikibook.final_pr.team.dto;

import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.team.domain.TeamMember;
import kr.co.wikibook.final_pr.team.domain.TeamMemberRole;

public record TeamMemberResponse(
        Long id,
        Long userId,
        String nickname,
        TeamMemberRole role,
        LocalDateTime joinedAt
) {
    public static TeamMemberResponse from(TeamMember member) {
        return new TeamMemberResponse(
                member.getId(),
                member.getUser().getId(),
                member.getUser().getNickname(),
                member.getRole(),
                member.getJoinedAt()
        );
    }
}
