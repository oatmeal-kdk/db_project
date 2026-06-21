package kr.co.wikibook.final_pr.tournament.controller;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import kr.co.wikibook.final_pr.common.auth.CurrentUserContext;
import kr.co.wikibook.final_pr.tournament.dto.TournamentCreateRequest;
import kr.co.wikibook.final_pr.tournament.dto.TournamentResponse;
import kr.co.wikibook.final_pr.tournament.dto.TournamentUpdateRequest;
import kr.co.wikibook.final_pr.tournament.service.TournamentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {

    private final TournamentService tournamentService;
    private final CurrentUserContext currentUserContext;

    public TournamentController(TournamentService tournamentService, CurrentUserContext currentUserContext) {
        this.tournamentService = tournamentService;
        this.currentUserContext = currentUserContext;
    }

    @GetMapping
    public ResponseEntity<List<TournamentResponse>> findAll() {
        return ResponseEntity.ok(tournamentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TournamentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(tournamentService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TournamentResponse> create(@Valid @RequestBody TournamentCreateRequest request) {
        TournamentResponse response = tournamentService.create(currentUserContext.getCurrentUserId(), request);
        return ResponseEntity
                .created(URI.create("/api/tournaments/" + response.id()))
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TournamentResponse> update(@PathVariable Long id, @Valid @RequestBody TournamentUpdateRequest request) {
        return ResponseEntity.ok(tournamentService.update(currentUserContext.getCurrentUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tournamentService.delete(currentUserContext.getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
