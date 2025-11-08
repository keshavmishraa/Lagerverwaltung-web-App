package com.example.lagerverwaltung.controllers;

import com.example.lagerverwaltung.services.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final InventoryService service;

    public StatsController(InventoryService service) { this.service = service; }

    @GetMapping("/top-selling")
    public List<Map<String, Object>> topSelling() { return service.getTopSelling(); }

    @GetMapping("/aging-stock")
    public List<Map<String, Object>> agingStock() { return service.getAgingBatches(); }
}
