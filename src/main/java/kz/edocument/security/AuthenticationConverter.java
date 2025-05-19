package kz.edocument.security;

import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.server.authentication.ServerAuthenticationConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

import static kz.edocument.security.OrganizationCredentialsHeader.HEADER_API_KEY;
import static kz.edocument.security.OrganizationCredentialsHeader.HEADER_API_SECRET;

@Component
public class AuthenticationConverter implements ServerAuthenticationConverter {
    @Override
    public Mono<Authentication> convert(ServerWebExchange exchange) {
        HttpHeaders headers = exchange.getRequest().getHeaders();
        Mono<List<String>> apiKeyMono = getHeaderValues(headers, HEADER_API_KEY);
        Mono<List<String>> apiSecretMono = getHeaderValues(headers, HEADER_API_SECRET);

        return Mono
                .zip(apiKeyMono, apiSecretMono)
                .map(tuple -> {
                    String apiKey = tuple.getT1().get(0);
                    String apiSecret = tuple.getT2().get(0);
                    return new OrganizationAuthentication(apiKey, apiSecret);
                });

    }

    private static Mono<List<String>> getHeaderValues(HttpHeaders headers, String headerApiKey) {
        return Mono.justOrEmpty(headers.get(headerApiKey)).filter(headerValues -> !headerValues.isEmpty());
    }
}