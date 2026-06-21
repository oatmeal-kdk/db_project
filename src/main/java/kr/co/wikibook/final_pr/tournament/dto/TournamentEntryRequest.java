package kr.co.wikibook.final_pr.tournament.dto;

import jakarta.validation.constraints.NotNull;

public record TournamentEntryRequest(
        @NotNull Long teamId
) {
}
