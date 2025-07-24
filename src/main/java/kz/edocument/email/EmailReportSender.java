package kz.edocument.email;

import reactor.core.publisher.Mono;

import java.io.InputStream;

public interface EmailReportSender {

  Mono<Void> sendReport(String[] to, String subject, String text, String textMimeType);

  Mono<Void> sendReport(String[] to, String subject, InputStream attachment, String attachmentName, String attachmentMimeType);
}
