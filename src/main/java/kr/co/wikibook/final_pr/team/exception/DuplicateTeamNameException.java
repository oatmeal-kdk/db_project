package kr.co.wikibook.final_pr.team.exception;

public class DuplicateTeamNameException extends RuntimeException {

    public DuplicateTeamNameException(String name) {
        super("Team name already exists. name=" + name);
    }
}
