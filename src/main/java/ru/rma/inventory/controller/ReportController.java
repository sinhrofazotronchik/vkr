package ru.rma.inventory.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.rma.inventory.service.ReportService;

import java.io.IOException;

import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/inventory")
    @PreAuthorize("hasRole('ACCOUNTANT') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateFullReport() throws IOException {
        return exportReport("full", null, "xlsx");
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ACCOUNTANT') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateUserReport(@PathVariable String userId) throws IOException {
        return exportReport("user", userId, "xlsx");
    }

    @GetMapping("/written-off")
    @PreAuthorize("hasRole('ACCOUNTANT') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateWrittenOffReport() throws IOException {
        return exportReport("writtenOff", null, "xlsx");
    }

    @GetMapping("/export")
    @PreAuthorize("hasRole('ACCOUNTANT') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam String type,      // full, user, writtenOff
            @RequestParam(required = false) String userId,
            @RequestParam String format     // pdf или xlsx
    ) throws IOException {
        ReportService.ReportType reportType = parseReportType(type);
        byte[] data;

        if ("xlsx".equalsIgnoreCase(format)) {
            data = reportService.generateExcelReport(reportType, userId);
            String filename = getFilename(reportType, "xlsx");
            return ResponseEntity.ok()
                    .header(CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } else if ("pdf".equalsIgnoreCase(format)) {
            byte[] excelData = reportService.generateExcelReport(reportType, userId);
            data = reportService.generatePdfReport(excelData, reportType);
            String filename = getFilename(reportType, "pdf");
            return ResponseEntity.ok()
                    .header(CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(data);
        } else {
            throw new IllegalArgumentException("Поддерживаемые форматы: xlsx, pdf");
        }
    }

    private ReportService.ReportType parseReportType(String type) {
        return switch (type.toLowerCase()) {
            case "full" -> ReportService.ReportType.FULL;
            case "user" -> ReportService.ReportType.USER;
            case "writtenoff", "written_off" -> ReportService.ReportType.WRITTEN_OFF;
            default -> throw new IllegalArgumentException("Неизвестный тип отчета: " + type);
        };
    }

    private String getFilename(ReportService.ReportType type, String ext) {
        return switch (type) {
            case FULL -> "inventory_report." + ext;
            case USER -> "user_equipment_report." + ext;
            case WRITTEN_OFF -> "written_off_report." + ext;
        };
    }
}