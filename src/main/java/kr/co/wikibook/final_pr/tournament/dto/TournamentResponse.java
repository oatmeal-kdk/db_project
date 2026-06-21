package kr.co.wikibook.final_pr.tournament.dto;

import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.tournament.domain.Tournament;
import kr.co.wikibook.final_pr.tournament.domain.TournamentStatus;

public record TournamentResponse(
        Long id,
        String title,
        String game,
        String description,
        Integer maxParticipants,
        Integer teamSize,
        Integer maxTeams,
        LocalDateTime startTime,
        TournamentStatus status,
        Long creatorId,
        String creatorNickname,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TournamentResponse from(Tournament tournament) {
        return new TournamentResponse(
                tournament.getId(),
                tournament.getTitle(),
                tournament.getGame(),
                tournament.getDescription(),
                tournament.getMaxParticipants(),
                tournament.getTeamSize(),
                tournament.getMaxTeams(),
                tournament.getStartTime(),
                tournament.getStatus(),
                tournament.getCreator().getId(),
                tournament.getCreator().getNickname(),
                tournament.getCreatedAt(),
                tournament.getUpdatedAt()
        );
    }
}
