package kr.co.wikibook.final_pr.team.exception;

public class AlreadyTeamMemberException extends RuntimeException {

    public AlreadyTeamMemberException(Long teamId, Long userId) {
        super("User is already a team member. teamId=" + teamId + ", userId=" + userId);
    }
}
