package kr.co.wikibook.final_pr.tournament.exception;

public class TournamentNotFoundException extends RuntimeException {

    public TournamentNotFoundException(Long id) {
        super("Tournament not found. id=" + id);
    }
}
