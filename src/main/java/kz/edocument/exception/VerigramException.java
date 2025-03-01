package kz.edocument.exception;

import kz.edocument.model.Session;
import lombok.Getter;

@Getter
public class VerigramException extends RuntimeException {
    private Session session;
    public VerigramException(String message, Session session) {
        super(message);
        this.session = session;
    }
}
