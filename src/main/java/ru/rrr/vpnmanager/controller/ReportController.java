package ru.rrr.vpnmanager.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.rrr.vpnmanager.service.ReportService;

import java.io.IOException;

import static org.springframework.http.HttpHeaders.CONTENT_DISPOSITION;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/inventory")
    @PreAuthorize("hasRole('ACCOUNTANT') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateInventoryReport() throws IOException {
        byte[] report = reportService.generateInventoryReport();

        return ResponseEntity.ok()
                .header(CONTENT_DISPOSITION,
                        "attachment; filename=inventory_report.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(report);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('ACCOUNTANT') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateUserReport(@PathVariable String userId) throws IOException {
        byte[] report = reportService.generateUserEquipmentReport(userId);

        return ResponseEntity.ok()
                .header(CONTENT_DISPOSITION,
                        "attachment; filename=user_equipment_report.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(report);
    }

    @GetMapping("/written-off")
    @PreAuthorize("hasRole('ACCOUNTANT') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> generateWrittenOffReport() throws IOException {
        byte[] report = reportService.generateWrittenOffReport();

        return ResponseEntity.ok()
                .header(CONTENT_DISPOSITION,
                        "attachment; filename=written_off_report.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(report);
    }
}