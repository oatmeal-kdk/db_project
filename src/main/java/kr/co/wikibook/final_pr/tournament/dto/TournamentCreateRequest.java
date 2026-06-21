package kr.co.wikibook.final_pr.tournament.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.tournament.domain.TournamentStatus;

public record TournamentCreateRequest(
        @NotBlank String title,
        @NotBlank String game,
        String description,
        @NotNull @Min(2) Integer maxParticipants,
        @Min(1) Integer teamSize,
        @Min(1) Integer maxTeams,
        @NotNull LocalDateTime startTime,
        TournamentStatus status
) {
    public TournamentStatus statusOrDefault() {
        return status == null ? TournamentStatus.RECRUITING : status;
    }

    public Integer teamSizeOrDefault() {
        return teamSize == null ? 1 : teamSize;
    }

    public Integer maxTeamsOrDefault() {
        return maxTeams == null ? maxParticipants : maxTeams;
    }
}
