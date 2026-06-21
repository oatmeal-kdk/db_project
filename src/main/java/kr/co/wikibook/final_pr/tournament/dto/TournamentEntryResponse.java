package kr.co.wikibook.final_pr.tournament.dto;

import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.tournament.domain.TournamentEntry;

public record TournamentEntryResponse(
        Long id,
        Long tournamentId,
        String tournamentTitle,
        Long teamId,
        String teamName,
        String game,
        Long captainId,
        String captainNickname,
        LocalDateTime registeredAt
) {
    public static TournamentEntryResponse from(TournamentEntry entry) {
        return new TournamentEntryResponse(
                entry.getId(),
                entry.getTournament().getId(),
                entry.getTournament().getTitle(),
                entry.getTeam().getId(),
                entry.getTeam().getName(),
                entry.getTeam().getGame(),
                entry.getTeam().getCaptain().getId(),
                entry.getTeam().getCaptain().getNickname(),
                entry.getRegisteredAt()
        );
    }
}
