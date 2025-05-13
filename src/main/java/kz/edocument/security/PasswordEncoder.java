package kz.edocument.security;

import org.springframework.stereotype.Component;

@Component
public interface PasswordEncoder {
    String encodePassword(String rawPassword);
    boolean isMatches(String rawPassword, String encodedPassword);
}
