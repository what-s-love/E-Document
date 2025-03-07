package kz.edocument.exception;

import kz.edocument.model.Session;
import lombok.Getter;

@Getter
public class PdfServiceException extends RuntimeException {
    private Session session;
    public PdfServiceException(String message, Session session) {
        super(message);
        this.session = session;
    }
}
