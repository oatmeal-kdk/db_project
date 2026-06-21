package kr.co.wikibook.final_pr.user.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String email) {
        super("Email already exists. email=" + email);
    }
}
