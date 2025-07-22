package kz.edocument.scheduler.report.monthly.item;

import java.time.OffsetDateTime;

public record FonbetMonthlyReportItem(
        Long sessionId,
        String userId,
        OffsetDateTime createdAt,
        String status,
        String sessionIdVerigram,
        String iin,
        String docType,
        String organizationName) {
}