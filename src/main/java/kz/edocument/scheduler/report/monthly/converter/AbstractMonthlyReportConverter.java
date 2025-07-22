package kz.edocument.scheduler.report.monthly.converter;

import lombok.Getter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.List;
import java.util.function.Function;

public abstract class AbstractMonthlyReportConverter<T> implements MonthlyReportConverter<T> {
    protected abstract String getReportName();

    protected abstract List<ColumnDescriptor> getColumns();

    protected final class ColumnDescriptor {
        @Getter
        private final String name;
        private final Function<T, String> valueExtractor;

        public ColumnDescriptor(String name, Function<T, String> valueExtractor) {
            this.name = name;
            this.valueExtractor = valueExtractor;
        }

        public String getValue(T item) {
            return valueExtractor.apply(item);
        }
    }

    @Override
    public Sheet createSheetFromData(Workbook workbook, T[] items) {
        String sheetName = getReportName();
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            sheet = workbook.createSheet(getReportName());
            buildHeader(sheet);
            fillItems(sheet, items);
            resizeColumns(sheet);
        }
        return sheet;
    }

    protected void buildHeader(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        CellStyle boldStyle = createBoldStyle(sheet.getWorkbook());

        List<ColumnDescriptor> columns = getColumns();
        for (int i = 0; i < columns.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(columns.get(i).getName());
            cell.setCellStyle(boldStyle);
        }
    }

    protected void fillItems(Sheet sheet, T[] items) {
        List<ColumnDescriptor> columns = getColumns();
        for (int rowNum = 0; rowNum < items.length; rowNum++) {
            Row row = sheet.createRow(rowNum + 1);
            T item = items[rowNum];

            for (int colNum = 0; colNum < columns.size(); colNum++) {
                row.createCell(colNum)
                        .setCellValue(columns.get(colNum).getValue(item));
            }
        }
    }

    protected void resizeColumns(Sheet sheet) {
        for (int i = 0; i < getColumns().size(); i++) {
            sheet.autoSizeColumn(i);
        }
    }

    protected CellStyle createBoldStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }
}
