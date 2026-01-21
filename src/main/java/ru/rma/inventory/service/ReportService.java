package ru.rma.inventory.service;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import ru.rma.inventory.entity.InventoryItem;
import ru.rma.inventory.repository.InventoryItemRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final InventoryItemRepository inventoryRepository;

    public byte[] generateInventoryReport() throws IOException {
        List<InventoryItem> items = inventoryRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Инвентаризация оборудования");

            // Создание стилей
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // Заголовки
            Row headerRow = sheet.createRow(0);
            String[] headers = {"№", "Тип", "Модель", "Серийный номер", "Инв. номер",
                    "ОС", "Office", "В домене", "Статус", "Пользователь", "Дата добавления"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }

            // Данные
            int rowNum = 1;
            for (InventoryItem item : items) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(rowNum - 1);
                row.createCell(1).setCellValue(item.getType());
                row.createCell(2).setCellValue(item.getModel());
                row.createCell(3).setCellValue(item.getSerial());
                row.createCell(4).setCellValue(item.getInventoryNumber());
                row.createCell(5).setCellValue(item.getOs() != null ? item.getOs() : "");
                row.createCell(6).setCellValue(item.getOfficeVersion() != null ? item.getOfficeVersion() : "");
                row.createCell(7).setCellValue(item.getInDomain() != null && item.getInDomain() ? "Да" : "Нет");
                row.createCell(8).setCellValue("Активно");
                row.createCell(9).setCellValue(item.getAccount() != null ? item.getAccount().getEmail() : "");
                row.createCell(10).setCellValue(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));

                for (int i = 0; i < headers.length; i++) {

                    try{
                        row.getCell(i).setCellStyle(dataStyle);
                    }
                    catch (Exception e){
                        System.out.println(e);
                    }
                }
            }

            // Авторазмер колонок
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Сохранение в ByteArrayOutputStream
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }



    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.LEFT);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    public byte[] generateUserEquipmentReport(String userId) throws IOException {
        List<InventoryItem> items = inventoryRepository.findByAccountId(userId);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Оборудование пользователя");

            // Создание стилей
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // Заголовки
            Row headerRow = sheet.createRow(0);
            String[] headers = {"№", "Тип", "Модель", "Серийный номер", "Инв. номер",
                    "ОС", "Office", "В домене", "Статус", "Дата добавления"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }

            // Данные
            int rowNum = 1;
            for (InventoryItem item : items) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(rowNum - 1);
                row.createCell(1).setCellValue(item.getType());
                row.createCell(2).setCellValue(item.getModel());
                row.createCell(3).setCellValue(item.getSerial());
                row.createCell(4).setCellValue(item.getInventoryNumber());
                row.createCell(5).setCellValue(item.getOs() != null ? item.getOs() : "");
                row.createCell(6).setCellValue(item.getOfficeVersion() != null ? item.getOfficeVersion() : "");
                row.createCell(7).setCellValue(item.getInDomain() != null && item.getInDomain() ? "Да" : "Нет");
                row.createCell(8).setCellValue(item.getStatus() != null ? item.getStatus() : "Неизвестно");
                row.createCell(9).setCellValue(
                        item.getCreatedAt() != null
                                ? item.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                : ""
                );

                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }

            // Авторазмер колонок
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] generateWrittenOffReport() throws IOException {
        // Предположим, что списанное оборудование имеет статус "Списано"
        List<InventoryItem> items = inventoryRepository.findByStatus("Списано");

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Списанное оборудование");

            // Создание стилей
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // Заголовки
            Row headerRow = sheet.createRow(0);
            String[] headers = {"№", "Тип", "Модель", "Серийный номер", "Инв. номер",
                    "ОС", "Office", "В домене", "Пользователь", "Дата списания"};

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }

            // Данные
            int rowNum = 1;
            for (InventoryItem item : items) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(rowNum - 1);
                row.createCell(1).setCellValue(item.getType());
                row.createCell(2).setCellValue(item.getModel());
                row.createCell(3).setCellValue(item.getSerial());
                row.createCell(4).setCellValue(item.getInventoryNumber());
                row.createCell(5).setCellValue(item.getOs() != null ? item.getOs() : "");
                row.createCell(6).setCellValue(item.getOfficeVersion() != null ? item.getOfficeVersion() : "");
                row.createCell(7).setCellValue(item.getInDomain() != null && item.getInDomain() ? "Да" : "Нет");
                row.createCell(8).setCellValue(item.getAccount() != null ? item.getAccount().getEmail() : "");
                row.createCell(9).setCellValue(
                        item.getWriteOffAt() != null
                                ? item.getWriteOffAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                : ""
                );

                for (int i = 0; i < headers.length; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }

            // Авторазмер колонок
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    public byte[] generateExcelReport(ReportType type, String userId) throws IOException {
        switch (type) {
            case FULL:
                return generateInventoryReport();
            case USER:
                return generateUserEquipmentReport(userId);
            case WRITTEN_OFF:
                return generateWrittenOffReport();
            default:
                throw new IllegalArgumentException("Неизвестный тип отчета: " + type);
        }
    }

    public enum ReportType {
        FULL, USER, WRITTEN_OFF
    }

    public byte[] generatePdfReport(byte[] excelData, ReportType type) throws IOException {
        // Упрощённая версия: создаем PDF на основе данных из Excel
        // На практике лучше использовать библиотеку для конвертации Excel -> PDF (например, Aspose.Cells, но это платно)
        // Здесь — простой PDF с заголовками и данными

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        try (PdfWriter writer = new PdfWriter(outputStream);
             PdfDocument pdfDoc = new PdfDocument(writer);
             Document document = new Document(pdfDoc)) {

            PdfFont font = PdfFontFactory.createFont();
            document.add(new Paragraph("Отчёт: " + type.name()).setFont(font).setBold());

            // Создаём таблицу
            float[] columnWidths = {1, 2, 2, 3, 2, 2, 2, 2, 2, 3};
            Table table = new Table(UnitValue.createPercentArray(columnWidths)).useAllAvailableWidth();

            // Заголовки
            addHeaderRow(table, type);

            // Данные — здесь мы просто показываем, что данные берутся из Excel
            // В реальном проекте нужно парсить Excel и заполнять PDF
            List<InventoryItem> items = getItemsByType(type, null); // userId пока игнорируем

            for (InventoryItem item : items) {
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(String.valueOf(items.indexOf(item) + 1))).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getType())).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getModel())).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getSerial())).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getInventoryNumber())).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getOs() != null ? item.getOs() : "")).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getOfficeVersion() != null ? item.getOfficeVersion() : "")).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getInDomain() != null && item.getInDomain() ? "Да" : "Нет")).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(item.getAccount() != null ? item.getAccount().getEmail() : "")).setFontSize(10));
                table.addCell(new com.itextpdf.layout.element.Cell().add(new Paragraph(
                        item.getWriteOffAt() != null
                                ? item.getWriteOffAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                                : ""
                )).setFontSize(10));
            }

            document.add(table);
        }

        return outputStream.toByteArray();
    }

    private void addHeaderRow(Table table, ReportType type) {
        String[] headers;
        switch (type) {
            case FULL:
                headers = new String[]{"№", "Тип", "Модель", "Серийный номер", "Инв. номер", "ОС", "Office", "В домене", "Статус", "Пользователь", "Дата добавления"};
                break;
            case USER:
                headers = new String[]{"№", "Тип", "Модель", "Серийный номер", "Инв. номер", "ОС", "Office", "В домене", "Статус", "Дата добавления"};
                break;
            case WRITTEN_OFF:
                headers = new String[]{"№", "Тип", "Модель", "Серийный номер", "Инв. номер", "ОС", "Office", "В домене", "Пользователь", "Дата списания"};
                break;
            default:
                headers = new String[]{};
        }

        for (String header : headers) {
            com.itextpdf.layout.element.Cell cell = new com.itextpdf.layout.element.Cell().add(new Paragraph(header).setBold()).setBackgroundColor(ColorConstants.LIGHT_GRAY);
            table.addHeaderCell(cell);
        }
    }

    private List<InventoryItem> getItemsByType(ReportType type, String userId) {
        switch (type) {
            case FULL:
                return inventoryRepository.findAll();
            case USER:
                return inventoryRepository.findByAccountId(userId);
            case WRITTEN_OFF:
                return inventoryRepository.findByStatus("Списано");
            default:
                return List.of();
        }
    }

    public List<InventoryItem> applyFilters(
            String userId,
            String status,
            String equipmentType,
            LocalDateTime dateFrom,
            LocalDateTime dateTo) {

        // Начинаем с базового запроса
        List<InventoryItem> items = inventoryRepository.findAll();

        // Фильтрация по пользователю
        if (userId != null && !userId.isEmpty()) {
            items = items.stream()
                    .filter(item -> item.getAccount() != null && userId.equals(item.getAccount().getId()))
                    .toList();
        }

        // Фильтрация по статусу
        if (status != null && !status.isEmpty()) {
            items = items.stream()
                    .filter(item -> status.equals(item.getStatus()))
                    .toList();
        }

        // Фильтрация по типу оборудования
        if (equipmentType != null && !equipmentType.isEmpty()) {
            items = items.stream()
                    .filter(item -> equipmentType.equalsIgnoreCase(item.getType()))
                    .toList();
        }

        // Фильтрация по дате создания
        if (dateFrom != null) {
            items = items.stream()
                    .filter(item -> item.getCreatedAt() != null && !item.getCreatedAt().isBefore(dateFrom))
                    .toList();
        }
        if (dateTo != null) {
            items = items.stream()
                    .filter(item -> item.getCreatedAt() != null && !item.getCreatedAt().isAfter(dateTo))
                    .toList();
        }

        return items;
    }
}