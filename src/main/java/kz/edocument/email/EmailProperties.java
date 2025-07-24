package kz.edocument.email;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("report.email")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmailProperties {
  private String from;
  private SmtpProperties smtp;

  public record SmtpProperties(String host, Integer port, Boolean ssl, String username, String password) {}
}
