package kr.co.wikibook.final_pr.tournament.exception;

public class TournamentCapacityExceededException extends RuntimeException {

    public TournamentCapacityExceededException(Long tournamentId, Integer maxTeams) {
        super("Tournament entry capacity exceeded. tournamentId=" + tournamentId + ", maxTeams=" + maxTeams);
    }
}
