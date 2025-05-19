package kz.edocument.security;

import kz.edocument.exception.AuthenticationException;
import org.springframework.http.HttpHeaders;

import java.util.UUID;

public final class OrganizationCredentialsHeader {
    public static final String TOKEN_NAME = "Edocument-Organization-Token";
    public static final String HEADER_TOKEN = "X-ORG-TOKEN";
    public static final String HEADER_API_KEY = "X-API-KEY";
    public static final String HEADER_API_SECRET = "X-API-SECRET";

    public static UUID parseOrganizationToken(HttpHeaders headers) {
        if (!headers.containsKey(HEADER_TOKEN)) {
            return null;
        }

        String headerValue = headers.getFirst(HEADER_TOKEN);
        return parseOrganizationToken(headerValue);
    }

    public static UUID parseOrganizationToken(String headerValue) {
        if (headerValue == null || headerValue.isBlank()) {
            return null;
        }

        try {
            return UUID.fromString(headerValue);
        } catch (Exception e) {
            throw new AuthenticationException("Неверный токен организации");
        }
    }
}
