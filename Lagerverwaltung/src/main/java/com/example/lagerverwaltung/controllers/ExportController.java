package com.example.lagerverwaltung.controllers;

import com.example.lagerverwaltung.models.Article;
import com.example.lagerverwaltung.services.InventoryService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.util.List;

@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final InventoryService service;

    public ExportController(InventoryService service) { this.service = service; }

    @GetMapping("/inventory")
    public ResponseEntity<byte[]> exportInventory() throws Exception {
        List<Article> articles = service.getArticles(null);
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("Lagerbestand");
            Row header = sheet.createRow(0);
            String[] headers = {"ID", "Name", "Beschreibung", "Bestand", "Mindestbestand", "Unter Mindestbestand?"};
            for (int i=0;i<headers.length;i++) header.createCell(i).setCellValue(headers[i]);
            int rowIdx = 1;
            for (Article a : articles) {
                Row r = sheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(a.getId());
                r.createCell(1).setCellValue(a.getName());
                r.createCell(2).setCellValue(a.getDescription() == null ? "" : a.getDescription());
                r.createCell(3).setCellValue(a.getTotalStock());
                r.createCell(4).setCellValue(a.getMinStock());
                r.createCell(5).setCellValue(a.getTotalStock() < a.getMinStock() ? "Ja" : "Nein");
            }
            for (int i=0;i<headers.length;i++) sheet.autoSizeColumn(i);
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            wb.write(bos);
            byte[] bytes = bos.toByteArray();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=Lagerbestand.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(bytes);
        }
    }
}
