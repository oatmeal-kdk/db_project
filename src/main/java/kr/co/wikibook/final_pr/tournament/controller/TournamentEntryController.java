package kr.co.wikibook.final_pr.tournament.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import kr.co.wikibook.final_pr.common.auth.CurrentUserContext;
import kr.co.wikibook.final_pr.tournament.dto.TournamentEntryRequest;
import kr.co.wikibook.final_pr.tournament.dto.TournamentEntryResponse;
import kr.co.wikibook.final_pr.tournament.service.TournamentEntryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tournaments/{tournamentId}/entries")
public class TournamentEntryController {

    private final TournamentEntryService tournamentEntryService;
    private final CurrentUserContext currentUserContext;

    public TournamentEntryController(TournamentEntryService tournamentEntryService, CurrentUserContext currentUserContext) {
        this.tournamentEntryService = tournamentEntryService;
        this.currentUserContext = currentUserContext;
    }

    @PostMapping
    public ResponseEntity<TournamentEntryResponse> enter(@PathVariable Long tournamentId, @Valid @RequestBody TournamentEntryRequest request) {
        TournamentEntryResponse response = tournamentEntryService.enter(currentUserContext.getCurrentUserId(), tournamentId, request);
        return ResponseEntity.created(URI.create("/api/tournaments/" + tournamentId + "/entries/" + response.teamId()))
                .body(response);
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> cancel(@PathVariable Long tournamentId, @PathVariable Long teamId) {
        tournamentEntryService.cancel(currentUserContext.getCurrentUserId(), tournamentId, teamId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<TournamentEntryResponse>> findByTournament(@PathVariable Long tournamentId) {
        return ResponseEntity.ok(tournamentEntryService.findByTournament(tournamentId));
    }
}
