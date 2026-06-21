package kr.co.wikibook.final_pr.team.dto;

import java.time.LocalDateTime;
import java.util.List;
import kr.co.wikibook.final_pr.team.domain.Team;
import kr.co.wikibook.final_pr.team.domain.TeamMember;

public record TeamResponse(
        Long id,
        String name,
        String game,
        Long captainId,
        String captainNickname,
        int memberCount,
        List<TeamMemberResponse> members,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TeamResponse from(Team team, List<TeamMember> members) {
        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getGame(),
                team.getCaptain().getId(),
                team.getCaptain().getNickname(),
                members.size(),
                members.stream().map(TeamMemberResponse::from).toList(),
                team.getCreatedAt(),
                team.getUpdatedAt()
        );
    }
}
