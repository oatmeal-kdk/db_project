package kr.co.wikibook.final_pr.tournament.exception;

public class AlreadyTournamentEntryException extends RuntimeException {

    public AlreadyTournamentEntryException(Long tournamentId, Long teamId) {
        super("Team already entered tournament. tournamentId=" + tournamentId + ", teamId=" + teamId);
    }
}
