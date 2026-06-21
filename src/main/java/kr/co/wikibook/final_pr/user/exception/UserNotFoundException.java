package kr.co.wikibook.final_pr.user.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(Long id) {
        super("User not found. id=" + id);
    }
}
