package kz.edocument.scheduler.report.monthly.converter;

import jakarta.persistence.EntityManager;
import kz.edocument.scheduler.report.monthly.item.FonbetMonthlyReportItem;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.Callable;

@Slf4j
@Component
@ConditionalOnProperty(name = "report.monthly.org.fonbet.enable", havingValue = "true")
public class FonbetMonthlyReportConverter extends AbstractMonthlyReportConverter<FonbetMonthlyReportItem> {
    private static final String SQL = """
            select 
                s.id,
                s.userId,
                s.createdAt,
                s.status,
                pd.sessionIdVerigram,
                pd.iin,
                pd.docType,
                o.name
            )
            from Session s
            left join PersonalData pd on pd.session.id = s.id
            join Organization o on s.organization.id = o.id
            where o.id = :fonbetOrgId
            AND v.created_at >= date_trunc('month', now() - interval '1 month', 'UTC-05')
            AND v.created_at < date_trunc('month', now(), 'UTC-05')
            order by s.createdAt desc
            """;

    private final EntityManager entityManager;

    private final Long fonbetOrgId;

    private final String fonbetOrgName;

    public FonbetMonthlyReportConverter(EntityManager entityManager,
                                        @Value("${report.monthly.org.fonbet.id}")Long fonbetOrgId,
                                        @Value("${report.monthly.org.fonbet.name}")String fonbetOrgName) {
        this.entityManager = entityManager;
        this.fonbetOrgId = fonbetOrgId;
        this.fonbetOrgName = fonbetOrgName;
    }

    @Override
    protected String getReportName() {
        return fonbetOrgName;
    }

    @Override
    protected List<ColumnDescriptor> getColumns() {
        return List.of(
                new ColumnDescriptor("Session ID", item -> String.valueOf(item.sessionId())),
                new ColumnDescriptor("User ID", FonbetMonthlyReportItem::userId),
                new ColumnDescriptor("Created at", item -> item.createdAt() == null ? null : String.valueOf(item.createdAt().atZoneSameInstant(ZoneId.of("Asia/Almaty")).toOffsetDateTime())),
                new ColumnDescriptor("Status", FonbetMonthlyReportItem::status),
                new ColumnDescriptor("Verigram Session ID", FonbetMonthlyReportItem::sessionIdVerigram),
                new ColumnDescriptor("Document type", FonbetMonthlyReportItem::docType),
                new ColumnDescriptor("IIN", FonbetMonthlyReportItem::iin),
                new ColumnDescriptor("Organization Name", FonbetMonthlyReportItem::organizationName)
        );
    }

    @Override
    public Mono<Sheet> generateReportSheet(Workbook workbook) {
        return fetchData()
                .filter(list -> !list.isEmpty())
                .map(list -> createSheetFromData(workbook, list.toArray(new FonbetMonthlyReportItem[0])))
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("No data found for {} report", fonbetOrgName);
                    return Mono.empty();
                }));
    }

    private Mono<List<FonbetMonthlyReportItem>> fetchData() {
        return Mono.fromCallable((Callable<List<FonbetMonthlyReportItem>>) () -> {
                    try {
                        return entityManager.createNativeQuery(SQL, FonbetMonthlyReportItem.class)
                                .setParameter("fonbetOrgId", fonbetOrgId)
                                .getResultList();
                    } catch (Exception e) {
                        log.error("Error fetching data for {} report", fonbetOrgName, e);
                        throw new RuntimeException(e);
                    }
                })
                .subscribeOn(Schedulers.boundedElastic());    }
}



