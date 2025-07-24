package kz.edocument.scheduler.report.monthly.converter;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import reactor.core.publisher.Mono;

public interface MonthlyReportConverter<T> {
    Mono<Sheet> generateReportSheet(Workbook workbook);

    Sheet createSheetFromData(Workbook workbook, T[] items);
}