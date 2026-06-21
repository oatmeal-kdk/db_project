package kr.co.wikibook.final_pr.team.exception;

public class TeamMemberNotFoundException extends RuntimeException {

    public TeamMemberNotFoundException(Long teamId, Long userId) {
        super("Team member not found. teamId=" + teamId + ", userId=" + userId);
    }
}
