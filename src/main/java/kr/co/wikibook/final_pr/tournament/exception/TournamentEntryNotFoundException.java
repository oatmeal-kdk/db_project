package kr.co.wikibook.final_pr.tournament.exception;

public class TournamentEntryNotFoundException extends RuntimeException {

    public TournamentEntryNotFoundException(Long tournamentId, Long teamId) {
        super("Tournament entry not found. tournamentId=" + tournamentId + ", teamId=" + teamId);
    }
}
