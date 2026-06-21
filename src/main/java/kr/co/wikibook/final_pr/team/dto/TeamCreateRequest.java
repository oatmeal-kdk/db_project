package kr.co.wikibook.final_pr.team.dto;

import jakarta.validation.constraints.NotBlank;

public record TeamCreateRequest(
        @NotBlank String name,
        @NotBlank String game
) {
}
