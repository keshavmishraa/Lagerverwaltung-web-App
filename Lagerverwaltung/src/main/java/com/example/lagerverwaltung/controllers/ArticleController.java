package com.example.lagerverwaltung.controllers;

import com.example.lagerverwaltung.models.Article;
import com.example.lagerverwaltung.services.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final InventoryService service;

    public ArticleController(InventoryService service) {
        this.service = service;
    }

    @GetMapping
    public List<Article> list(@RequestParam(value = "search", required = false) String search) {
        return service.getArticles(search);
    }

    @GetMapping("/low-stock")
    public List<Article> lowStock() {
        return service.getLowStock();
    }

    @PostMapping
    public ResponseEntity<Article> create(@RequestBody Article a) {
        Article created = service.createArticle(a);
        return ResponseEntity.created(URI.create("/api/articles/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Article update(@PathVariable Long id, @RequestBody Article a) {
        return service.updateArticle(id, a);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }
}
