package kr.co.wikibook.final_pr.tournament.exception;

public class TournamentTeamSizeMismatchException extends RuntimeException {

    public TournamentTeamSizeMismatchException(Integer requiredTeamSize, long actualTeamSize) {
        super("Team size does not match tournament team size. required=" + requiredTeamSize + ", actual=" + actualTeamSize);
    }
}
