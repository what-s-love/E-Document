package kz.edocument.service;

import kz.edocument.dto.DocRequestDto;
import kz.edocument.dto.VerigramSessionDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerigramService {
    private final WebClient webClient;
    private final HmacService hmacService;

    @Value("${verigram.api.url}")
    String url;
    @Value("${verigram.api.key}")
    String paydalaApiKey;
    @Value("${verigram.api.secret}")
    String paydalaApiSecret;


    public Mono<VerigramSessionDto> fetchDataAsync(DocRequestDto requestDto, Long clientId)
    {
        String urn = "/egov/doc/shared?code=" + requestDto.getCode();

        long timestamp = Instant.now().getEpochSecond();
        log.info("Generated timestamp: " + String.valueOf(timestamp));
        String hmac = hmacService.generateHmac(timestamp, urn, paydalaApiSecret);
        log.info("Generated hmac: " + hmac);

        return webClient.post()
                .uri(url + urn)
                .header("X-Verigram-Api-Version", "2.0.0")
                .header("X-Verigram-Api-Key", paydalaApiKey)
                .header("X-Verigram-Hmac-SHA256", hmac)
                .header("X-Verigram-Ts", String.valueOf(timestamp))
                .header("X-Verigram-Person-Id", String.valueOf(clientId))
                .retrieve()
                .onStatus(
                        HttpStatusCode::isError,
                        clientResponse -> clientResponse.createException().flatMap(Mono::error)
                )
                .bodyToMono(VerigramSessionDto.class);
    }
}
