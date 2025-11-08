package com.example.lagerverwaltung.controllers;

import com.example.lagerverwaltung.services.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    record AddStockRequest(int quantity, BigDecimal purchasePrice) {}
    record RemoveStockRequest(int quantity) {}

    @PostMapping("/articles/{id}/addStock")
    public ResponseEntity<?> addStock(@PathVariable Long id, @RequestBody AddStockRequest req, Authentication auth) {
        service.addStock(id, req.quantity(), req.purchasePrice(), auth.getName());
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/articles/{id}/removeStock")
    public ResponseEntity<?> removeStock(@PathVariable Long id, @RequestBody RemoveStockRequest req, Authentication auth) {
        try {
            service.removeStock(id, req.quantity(), auth.getName());
            return ResponseEntity.ok(Map.of("status", "ok"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/value")
    public Map<String, Object> value() {
        return Map.of("totalValue", service.getTotalInventoryValue());
    }
}
