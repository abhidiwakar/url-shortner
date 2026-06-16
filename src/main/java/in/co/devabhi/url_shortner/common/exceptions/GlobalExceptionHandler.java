package in.co.devabhi.url_shortner.common.exceptions;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import in.co.devabhi.url_shortner.common.dto.response.ApiErrorResponse;
import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleBadRequestException(ResourceNotFoundException ex,
                        HttpServletRequest request) {

                ApiErrorResponse response = new ApiErrorResponse(
                                Instant.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                ex.getMessage(),
                                ex.getLocalizedMessage(),
                                request.getRequestURI(),
                                null);
                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(ForbiddenException.class)
        public ResponseEntity<ApiErrorResponse> handleForbiddenException(ForbiddenException ex,
                        HttpServletRequest request) {

                ApiErrorResponse response = new ApiErrorResponse(
                                Instant.now(),
                                HttpStatus.FORBIDDEN.value(),
                                ex.getMessage(),
                                ex.getLocalizedMessage(),
                                request.getRequestURI(),
                                null);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiErrorResponse> handleMissingArgumentException(MethodArgumentNotValidException ex,
                        HttpServletRequest request) {
                Map<String, String> fieldErrors = new HashMap<String, String>();
                ex.getBindingResult().getFieldErrors().forEach(error -> {
                        fieldErrors.put(error.getField(), error.getDefaultMessage());
                });
                ApiErrorResponse response = new ApiErrorResponse(
                                Instant.now(),
                                HttpStatus.BAD_REQUEST.value(),
                                ex.getDetailMessageCode(),
                                "Validation error",
                                request.getRequestURI(),
                                fieldErrors);
                return ResponseEntity.badRequest().body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                Instant.now(),
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                                "Something went wrong! Please try again.", request.getRequestURI(), null);

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ApiErrorResponse> handleHttpMessageNotReadableException(Exception ex,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                Instant.now(),
                                HttpStatus.UNPROCESSABLE_CONTENT.value(),
                                HttpStatus.UNPROCESSABLE_CONTENT.getReasonPhrase(),
                                "Something went wrong! Please try again.", request.getRequestURI(), null);

                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(response);
        }

        @ExceptionHandler(NoResourceFoundException.class)
        public ResponseEntity<ApiErrorResponse> handleNoResourceFoundException(Exception ex,
                        HttpServletRequest request) {
                ApiErrorResponse response = new ApiErrorResponse(
                                Instant.now(),
                                HttpStatus.NOT_FOUND.value(), HttpStatus.NOT_FOUND.getReasonPhrase(),
                                "Not Found", request.getRequestURI(), null);

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

}
