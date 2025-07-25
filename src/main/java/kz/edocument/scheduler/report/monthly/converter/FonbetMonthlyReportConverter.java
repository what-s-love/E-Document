package kz.edocument.scheduler.report.monthly.converter;

import jakarta.annotation.PostConstruct;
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
                s.id as "sessionId",
                s.user_id as "userId",
                s.created_at as "createdAt",
                s.status,
                pd.session_id_verigram as "sessionIdVerigram",
                pd.iin,
                pd.doc_type as "docType",
                o.name as "organizationName"
            from sessions s
            left join personal_data pd on pd.session_id = s.id
            join organizations o on s.organization_id = o.id
            where s.organization_id = :fonbetOrgId
            AND s.created_at >= date_trunc('month', now() - interval '1 month', 'UTC-05')
            AND s.created_at < date_trunc('month', now(), 'UTC-05')
            order by s.created_at desc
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
                new ColumnDescriptor("User ID", item -> String.valueOf(item.userId())),
                new ColumnDescriptor("Created at", item -> item.createdAt() == null ? null : String.valueOf(item.createdAt().toLocalDateTime().atZone(ZoneId.of("Asia/Almaty")))),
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



