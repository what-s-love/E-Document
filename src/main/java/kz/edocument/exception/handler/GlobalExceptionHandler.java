package kz.edocument.exception.handler;

import kz.edocument.dto.DocResponseDto;
import kz.edocument.enums.SessionStatus;
import kz.edocument.exception.OrganizationNotFoundException;
import kz.edocument.exception.PdfServiceException;
import kz.edocument.exception.VerigramException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
//ToDo доделать хранение ошибок в БД
//ToDo Переделать возврат ResponseEntity на сохранение ошибки в БД, т.к. ошибка формируется в DocService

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
        log.info("Ошибка сервиса Verigram: " + exception.getMessage());
        return new ResponseEntity<>(
                DocResponseDto.builder()
                        .sessionStatus(SessionStatus.FAILED.getStatus())
                        .sessionId(exception.getSession().getId().toString())
                        .message("Ошибка получения электронного документа")
                        .build(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(PdfServiceException.class)
    public ResponseEntity<DocResponseDto> pdfServiceExceptionHandler(PdfServiceException exception) {
        return new ResponseEntity<>(
                DocResponseDto.builder()
                        .sessionStatus(SessionStatus.FAILED.getStatus())
                        .sessionId(exception.getSession().getId().toString())
                        .message(exception.getMessage())
                        .build(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<DocResponseDto> authenticationExceptionHandler(AuthenticationException exception) {
        return new ResponseEntity<>(
                DocResponseDto.builder()
                        .sessionStatus(SessionStatus.FAILED.getStatus())
                        .message(exception.getMessage())
                        .build(),
                HttpStatus.UNAUTHORIZED);
    }

//    private ErrorDetails buildError(Exception ex, WebRequest wr) {
//        return new ErrorDetails(
//                LocalDateTime.now(),
//                ex.getMessage(),
//                wr.getDescription(false)
//        );
//    }
}