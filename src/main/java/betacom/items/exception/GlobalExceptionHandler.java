package betacom.items.exception;

import betacom.items.dto.ErrorResponseDto;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OptimisticLockException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponseDto handleOptimisticLock(OptimisticLockException ex) {
        return ErrorResponseDto.builder()
            .error("VERSION_CONFLICT")
            .message(ex.getMessage())
            .timestamp(Instant.now())
            .build();
    }

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponseDto handleEntityNotFound(EntityNotFoundException ex) {
        return ErrorResponseDto.builder()
            .error("NOT_FOUND")
            .message(ex.getMessage())
            .timestamp(Instant.now())
            .build();
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponseDto handleGeneric(Exception ex) {
        return ErrorResponseDto.builder()
            .error("INTERNAL_SERVER_ERROR")
            .message(ex.getMessage())
            .timestamp(Instant.now())
            .build();
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponseDto handleAccessDenied(AccessDeniedException ex) {
        return ErrorResponseDto.builder()
            .error("FORBIDDEN")
            .message(ex.getMessage())
            .timestamp(Instant.now())
            .build();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDto handleBadRequest(IllegalArgumentException ex) {
        return ErrorResponseDto.builder()
            .error("BAD_REQUEST")
            .message(ex.getMessage())
            .timestamp(Instant.now())
            .build();
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponseDto handleConflict(IllegalStateException ex) {
        return ErrorResponseDto.builder()
            .error("CONFLICT")
            .message(ex.getMessage())
            .timestamp(Instant.now())
            .build();
    }

    @ExceptionHandler({UsernameNotFoundException.class, BadCredentialsException.class})
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponseDto handleAuthExceptions(RuntimeException ex) {
        return ErrorResponseDto.builder()
            .error("CONFLICT")
            .message(ex.getMessage())
            .timestamp(Instant.now())
            .build();
    }
}
