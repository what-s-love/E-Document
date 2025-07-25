package kz.edocument.scheduler.report.monthly.item;

import java.sql.Timestamp;
import java.time.Instant;

public record FonbetMonthlyReportItem(
        Long sessionId,
        Long userId,
        Timestamp createdAt,
        String status,
        String sessionIdVerigram,
        String iin,
        String docType,
        String organizationName) {
}