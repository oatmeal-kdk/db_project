package kr.co.wikibook.final_pr.tournament.exception;

public class TournamentAccessDeniedException extends RuntimeException {

    public TournamentAccessDeniedException(Long tournamentId, Long userId) {
        super("Tournament access denied. tournamentId=" + tournamentId + ", userId=" + userId);
    }
}
