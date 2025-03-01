package kz.edocument.service;

import kz.edocument.service.HmacService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.*;

class HmacServiceTest {
    private HmacService hmacService;

    @BeforeEach
    void setUp() {
        hmacService = new HmacService();
    }

    @Test
    void testGenerateHmac_Success() throws Exception {
        long timestamp = 1700000000L;
        String urn = "/test/api";
        String apiSecret = "mySecretKey";

        String message = timestamp + urn;
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] expectedHmacBytes = mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        String expectedHmac = HexFormat.of().formatHex(expectedHmacBytes);

        String actualHmac = hmacService.generateHmac(timestamp, urn, apiSecret);
        assertEquals(expectedHmac, actualHmac, "HMAC не совпадает с ожидаемым значением!");
    }

    @Test
    void testGenerateHmac_HandlesException() {
        Exception exception = assertThrows(RuntimeException.class, () ->
                hmacService.generateHmac(1700000000L, "/test/api", null)
        );
        assertTrue(exception.getMessage().contains("Error generating HMAC"));
    }
}