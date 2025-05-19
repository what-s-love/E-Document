package kz.edocument.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("spring.security.oauth2.resourceserver.jwt")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtConfigurationProperties {
    private String jwkSetUri;
}

