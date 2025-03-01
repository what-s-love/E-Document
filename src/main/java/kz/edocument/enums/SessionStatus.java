package kz.edocument.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.NoSuchElementException;

@Getter
@RequiredArgsConstructor
public enum SessionStatus {
    NEW("NEW"),
    SUCCESS("SUCCESS"),
    FAILED("FAILED");

    private final String status;

    public static SessionStatus getStatusEnum(String status) {
        return switch (status.toUpperCase()) {
            case "NEW" -> NEW;
            case "SUCCESS" -> SUCCESS;
            case "FAILED" -> FAILED;
            default -> throw new NoSuchElementException(String.format("No such session status: '%s'", status));
        };
    }

    @Override
    public String toString() {
        return status;
    }
}
