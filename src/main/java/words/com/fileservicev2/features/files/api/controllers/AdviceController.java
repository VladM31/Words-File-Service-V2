package words.com.fileservicev2.features.files.api.controllers;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import words.com.fileservicev2.features.files.api.responds.ErrorDetailsRespond;
import words.com.fileservicev2.features.files.api.responds.ErrorRespond;
import words.com.fileservicev2.features.files.main.exceptions.ExpiredTokenException;
import words.com.fileservicev2.features.files.main.exceptions.InvalidTokenException;
import words.com.fileservicev2.features.files.main.exceptions.StoredFileNotFoundException;
import words.com.fileservicev2.features.files.main.exceptions.UploadFileException;
import words.com.fileservicev2.features.files.net.exceptions.AudioGenerateException;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class AdviceController {
    private static final String INTERNAL_ERROR_MESSAGE = "Internal server error";
    private static final String AUDIO_UNAVAILABLE_MESSAGE = "Audio generation service is unavailable";

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BindException.class)
    public ErrorRespond handleValidation(BindException e) {
        var message = e.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("\n"));

        if (message.isBlank()) {
            message = e.getAllErrors().stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .collect(Collectors.joining("\n"));
        }

        return toRespond(message, e);
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            UploadFileException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ErrorRespond handleBadRequest(Exception e) {
        return toRespond(e.getMessage(), e);
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({InvalidTokenException.class, ExpiredTokenException.class})
    public ErrorRespond handleInvalidToken(RuntimeException e) {
        return toRespond(e.getMessage(), e);
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public ErrorRespond handleAccessDenied(AccessDeniedException e) {
        return toRespond(e.getMessage(), e);
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(StoredFileNotFoundException.class)
    public ErrorRespond handleNotFound(StoredFileNotFoundException e) {
        return toRespond(e.getMessage(), e);
    }

    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    @ExceptionHandler(AudioGenerateException.class)
    public ErrorRespond handleAudioGenerate(AudioGenerateException e) {
        log.error("Audio generation failed", e);
        return toRespond(AUDIO_UNAVAILABLE_MESSAGE, e);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorRespond> handleException(Exception e) {
        if (e instanceof ErrorResponse errorResponse) {
            return ResponseEntity.status(errorResponse.getStatusCode()).body(toRespond(e.getMessage(), e));
        }

        log.error("Unexpected exception", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(toRespond(INTERNAL_ERROR_MESSAGE, e));
    }

    private ErrorRespond toRespond(String message, Exception e) {
        return new ErrorRespond(new ErrorDetailsRespond(message, e.getClass().getSimpleName()));
    }
}
