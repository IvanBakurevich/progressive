package com.github.ivanbakurevich.progressive.core.controller.advice;

import com.github.ivanbakurevich.progressive.core.dto.ApiError;
import com.github.ivanbakurevich.progressive.core.exception.AlreadyExistsException;
import com.github.ivanbakurevich.progressive.core.exception.BusinessException;
import com.github.ivanbakurevich.progressive.core.exception.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class ExceptionControllerAdvice extends ResponseEntityExceptionHandler {

    @ExceptionHandler(value = {Exception.class})
    public ResponseEntity<Object> handleAll(Exception ex, WebRequest request) {
        return handleInternal(ex, request, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(value = {BusinessException.class})
    public ResponseEntity<Object> handleBusinessException(Exception ex, WebRequest request) {
        return handleInternal(ex, request, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = {EntityNotFoundException.class})
    public ResponseEntity<Object> handleNotFound(Exception ex, WebRequest request) {
        return handleInternal(ex, request, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = {AlreadyExistsException.class})
    public ResponseEntity<Object> handleAlreadyExist(Exception ex, WebRequest request) {
        return handleInternal(ex, request, HttpStatus.CONFLICT);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(f -> errors.put(f.getField(), f.getDefaultMessage()));
        String errorMessage = "Validation failed";
        return handleInternal(ex, request, HttpStatus.valueOf(status.value()), errorMessage, errors);
    }

    private ResponseEntity<Object> handleInternal(Exception ex,
                                                  WebRequest request,
                                                  HttpStatus httpStatus) {
        return handleInternal(ex, request, httpStatus, null, null);
    }

    private ResponseEntity<Object> handleInternal(Exception ex,
                                                  WebRequest request,
                                                  HttpStatus httpStatus,
                                                  String errorMessage,
                                                  Map<String, String> errors) {
        if (httpStatus.is5xxServerError()) {
            log.error("Server Error at {}: ", request.getDescription(false), ex);
        } else {
            log.warn("Client Error at {}: {}", request.getDescription(false), ex.getMessage());

            if (log.isDebugEnabled()) {
                log.debug("Stacktrace for client error: ", ex);
            }
        }
        ApiError apiError = ApiError.builder()
                .status(httpStatus.value())
                .message(errorMessage != null ? errorMessage : ex.getLocalizedMessage())
                .path(request.getDescription(false).replace("uri=", ""))
                .timestamp(LocalDateTime.now())
                .errors(errors)
                .build();
        return super.handleExceptionInternal(ex, apiError, HttpHeaders.EMPTY, httpStatus, request);
    }


}
