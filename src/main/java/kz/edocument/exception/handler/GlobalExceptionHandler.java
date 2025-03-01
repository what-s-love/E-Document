package kz.edocument.exception.handler;

import kz.edocument.dto.DocResponseDto;
import kz.edocument.enums.SessionStatus;
import kz.edocument.exception.OrganizationNotFoundException;
import kz.edocument.exception.VerigramException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
//ToDo доделать хранение ошибок в БД

    @ExceptionHandler(OrganizationNotFoundException.class)
    public ResponseEntity<DocResponseDto> entityNotFoundHandler(OrganizationNotFoundException exception) {
        return new ResponseEntity<>(
                DocResponseDto.builder()
                        .sessionStatus(SessionStatus.FAILED.getStatus())
                        .message(exception.getMessage())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(VerigramException.class)
    public ResponseEntity<DocResponseDto> verigramExceptionHandler(VerigramException exception) {
        return new ResponseEntity<>(
                DocResponseDto.builder()
                        .sessionStatus(SessionStatus.FAILED.getStatus())
                        .sessionId(exception.getSession().getId().toString())
                        .message(exception.getMessage())
                        .build(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

//    private ErrorDetails buildError(Exception ex, WebRequest wr) {
//        return new ErrorDetails(
//                LocalDateTime.now(),
//                ex.getMessage(),
//                wr.getDescription(false)
//        );
//    }
}