package kz.edocument.scheduler.report.monthly;

import jakarta.annotation.PostConstruct;
import kz.edocument.email.EmailReportSender;
import kz.edocument.scheduler.report.monthly.converter.MonthlyReportConverter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Slf4j
@Component
public class MonthlyReportScheduler {
    private final List<MonthlyReportConverter<?>> converters;
    private final EmailReportSender emailReportSender;
    private final String[] emailRecipients;


    public MonthlyReportScheduler(
            List<MonthlyReportConverter<?>> converters,
            EmailReportSender emailReportSender,
            @Value("${report.monthly.email-to}") String[] emailRecipients) {
        this.converters = converters;
        this.emailReportSender = emailReportSender;
        this.emailRecipients = emailRecipients;
    }

    @Scheduled(cron = "${report.monthly.cron}", zone = "Asia/Almaty")
    public void generateAndSendMonthlyReport() {
        log.info("Monthly report started to generate");
        Mono.fromCallable(XSSFWorkbook::new)
                .flatMap(workbook ->
                        Flux.fromIterable(converters)
                                .concatMap(converter -> converter.generateReportSheet(workbook)
                                        .onErrorResume(e -> {
                                            log.error("Error in converter {}", converter.getClass().getSimpleName() + ": " + e);
                                            return Mono.empty();
                                        }))
                                .then()
                                .thenReturn(workbook)
                )
                .flatMap(this::saveWorkbook)
                .flatMap(this::sendReport)
                .subscribe(
                        unused -> log.info("Monthly report sent successfully"),
                        error -> log.error("Failed to send monthly report", error)
                );
    }

    private Mono<ByteArrayInputStream> saveWorkbook(Workbook workbook) {
        return Mono.fromCallable(() -> {
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                return new ByteArrayInputStream(out.toByteArray());
            } finally {
                try {
                    workbook.close();
                } catch (IOException e) {
                    log.error("Error closing workbook", e);
                }
            }
        });
    }

    private Mono<Void> sendReport(ByteArrayInputStream reportStream) {
        return emailReportSender.sendReport(
                emailRecipients,
                "Ежемесячный отчет E-Document за " + LocalDate.now().minusMonths(1).getMonth().getDisplayName(TextStyle.FULL_STANDALONE, Locale.forLanguageTag("ru")),
                reportStream,
                "E-Document_Monthly-Report",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        );
    }
}
