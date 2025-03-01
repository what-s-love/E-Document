package kz.edocument.exception;

import java.util.NoSuchElementException;

public class OrganizationNotFoundException extends NoSuchElementException {
    public OrganizationNotFoundException(String message) {
        super(message);
    }
}
