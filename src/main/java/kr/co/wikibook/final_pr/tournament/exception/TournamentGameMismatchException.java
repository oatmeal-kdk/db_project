package kr.co.wikibook.final_pr.tournament.exception;

public class TournamentGameMismatchException extends RuntimeException {

    public TournamentGameMismatchException(String tournamentGame, String teamGame) {
        super("Team game does not match tournament game. tournamentGame=" + tournamentGame + ", teamGame=" + teamGame);
    }
}
