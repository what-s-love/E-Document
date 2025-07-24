package kz.edocument.email;

import jakarta.activation.DataHandler;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import lombok.extern.slf4j.Slf4j;
import org.apache.tika.mime.MimeTypes;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.InputStream;
import java.util.Properties;

@Slf4j
@Component
public class EmailReportSenderImpl implements EmailReportSender {
  private static final String CHARSET = "utf-8";

  private final EmailProperties properties;

  public EmailReportSenderImpl(EmailProperties properties) {
    this.properties = properties;
  }

  @Override
  public Mono<Void> sendReport(String[] to, String subject, String text, String textMimeType) {
    return Mono
        .fromRunnable(() -> doSend(to, subject, text, textMimeType))
        .subscribeOn(Schedulers.boundedElastic())
        .then();
  }

  @Override
  public Mono<Void> sendReport(
      String[] to,
      String subject,
      InputStream attachment,
      String attachmentName,
      String attachmentMimeType) {
    return Mono
        .fromRunnable(() -> doSend(to, subject, attachment, attachmentName, attachmentMimeType))
        .subscribeOn(Schedulers.boundedElastic())
        .then();
  }

  private void doSend(String[] to, String subject, String text, String textMimeType) {
    EmailProperties.SmtpProperties smtp = properties.getSmtp();
    Properties smtpProperties = getSmtpProperties(smtp);
    Session session = Session.getInstance(smtpProperties, new Authenticator() {
      @Override
      protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(smtp.username(), smtp.password());
      }
    });

    try {
      MimeMessage message = new MimeMessage(session);
      message.setFrom(properties.getFrom());
      message.setSubject(subject, CHARSET);
      message.setText(subject, CHARSET);
      message.setContent(text, textMimeType);

      for (String recipient : to) {
        message.addRecipients(Message.RecipientType.TO, recipient);
      }

      Transport.send(message);
    } catch (Exception e) {
      throw new RuntimeException("Error sending email", e);
    }
  }

  private void doSend(
      String[] to,
      String subject,
      InputStream attachment,
      String attachmentName,
      String attachmentMimeType) {
    EmailProperties.SmtpProperties smtp = properties.getSmtp();
    Properties smtpProperties = getSmtpProperties(smtp);
    Session session = Session.getInstance(smtpProperties, new Authenticator() {
      @Override
      protected PasswordAuthentication getPasswordAuthentication() {
        return new PasswordAuthentication(smtp.username(), smtp.password());
      }
    });

    try (attachment) {
      MimeMessage message = new MimeMessage(session);

      message.setFrom(properties.getFrom());
      message.setSubject(subject, CHARSET);

      for (String entry : to) {
        message.addRecipients(Message.RecipientType.TO, entry);
      }

      MimeBodyPart bodyPart = new MimeBodyPart();
      bodyPart.setText(subject, CHARSET);

      MimeBodyPart attachmentPart = new MimeBodyPart();
      ByteArrayDataSource dataSource = new ByteArrayDataSource(attachment, attachmentMimeType);
      attachmentPart.setDataHandler(new DataHandler(dataSource));
      String fileExtension = MimeTypes.getDefaultMimeTypes().forName(attachmentMimeType).getExtension();

      attachmentPart.setFileName(attachmentName + fileExtension);

      MimeMultipart mimeMultipart = new MimeMultipart();
      mimeMultipart.addBodyPart(bodyPart);
      mimeMultipart.addBodyPart(attachmentPart);

      message.setContent(mimeMultipart);

      Transport.send(message);
    } catch (Exception e) {
      throw new RuntimeException("Error sending email", e);
    }
  }

  private static Properties getSmtpProperties(EmailProperties.SmtpProperties smtp) {
    Properties smtpProperties = new Properties();
    smtpProperties.put("mail.smtp.host", smtp.host());
    smtpProperties.put("mail.smtp.port", smtp.port());
    smtpProperties.put("mail.smtp.auth", "true");
    smtpProperties.put("mail.smtp.ssl.trust", "*");
    smtpProperties.put("mail.smtp.ssl.enable", smtp.ssl());
    smtpProperties.put("mail.smtp.timeout", 10 * 60 * 1000);
    return smtpProperties;
  }
}
