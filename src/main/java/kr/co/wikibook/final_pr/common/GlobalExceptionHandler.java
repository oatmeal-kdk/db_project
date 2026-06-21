package kr.co.wikibook.final_pr.common;

import java.time.LocalDateTime;
import kr.co.wikibook.final_pr.team.exception.AlreadyTeamMemberException;
import kr.co.wikibook.final_pr.team.exception.DuplicateTeamNameException;
import kr.co.wikibook.final_pr.team.exception.TeamAccessDeniedException;
import kr.co.wikibook.final_pr.team.exception.TeamMemberNotFoundException;
import kr.co.wikibook.final_pr.team.exception.TeamNotFoundException;
import kr.co.wikibook.final_pr.tournament.exception.AlreadyTournamentEntryException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentAccessDeniedException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentCapacityExceededException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentEntryNotFoundException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentGameMismatchException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentNotFoundException;
import kr.co.wikibook.final_pr.tournament.exception.TournamentTeamSizeMismatchException;
import kr.co.wikibook.final_pr.user.exception.DuplicateEmailException;
import kr.co.wikibook.final_pr.user.exception.InvalidCredentialsException;
import kr.co.wikibook.final_pr.user.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TournamentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTournamentNotFound(TournamentNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), exception.getMessage()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), exception.getMessage()));
    }

    @ExceptionHandler(TournamentAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleTournamentAccessDenied(TournamentAccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.FORBIDDEN.value(), exception.getMessage()));
    }

    @ExceptionHandler(TeamNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTeamNotFound(TeamNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), exception.getMessage()));
    }

    @ExceptionHandler(TeamMemberNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTeamMemberNotFound(TeamMemberNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), exception.getMessage()));
    }

    @ExceptionHandler(TournamentEntryNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTournamentEntryNotFound(TournamentEntryNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.NOT_FOUND.value(), exception.getMessage()));
    }

    @ExceptionHandler(TeamAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleTeamAccessDenied(TeamAccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.FORBIDDEN.value(), exception.getMessage()));
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmail(DuplicateEmailException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), exception.getMessage()));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(InvalidCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.UNAUTHORIZED.value(), exception.getMessage()));
    }

    @ExceptionHandler(DuplicateTeamNameException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateTeamName(DuplicateTeamNameException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), exception.getMessage()));
    }

    @ExceptionHandler(AlreadyTeamMemberException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyTeamMember(AlreadyTeamMemberException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), exception.getMessage()));
    }

    @ExceptionHandler(AlreadyTournamentEntryException.class)
    public ResponseEntity<ErrorResponse> handleAlreadyTournamentEntry(AlreadyTournamentEntryException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), exception.getMessage()));
    }

    @ExceptionHandler(TournamentCapacityExceededException.class)
    public ResponseEntity<ErrorResponse> handleTournamentCapacityExceeded(TournamentCapacityExceededException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.CONFLICT.value(), exception.getMessage()));
    }

    @ExceptionHandler({
            TournamentGameMismatchException.class,
            TournamentTeamSizeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> handleTournamentEntryValidation(RuntimeException exception) {
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Invalid request");

        return ResponseEntity.badRequest()
                .body(new ErrorResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), message));
    }

    public record ErrorResponse(
            LocalDateTime timestamp,
            int status,
            String message
    ) {
    }
}
