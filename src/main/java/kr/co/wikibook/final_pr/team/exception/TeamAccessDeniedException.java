package kr.co.wikibook.final_pr.team.exception;

public class TeamAccessDeniedException extends RuntimeException {

    public TeamAccessDeniedException(Long teamId, Long userId) {
        super("Only the team captain can perform this action. teamId=" + teamId + ", userId=" + userId);
    }
}
