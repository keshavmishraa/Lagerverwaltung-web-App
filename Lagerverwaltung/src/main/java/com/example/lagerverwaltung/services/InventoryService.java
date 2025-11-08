package com.example.lagerverwaltung.services;

import com.example.lagerverwaltung.models.*;
import com.example.lagerverwaltung.repositories.ArticleRepository;
import com.example.lagerverwaltung.repositories.StockBatchRepository;
import com.example.lagerverwaltung.repositories.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InventoryService {

    private final ArticleRepository articleRepo;
    private final StockBatchRepository batchRepo;
    private final StockMovementRepository moveRepo;

    public InventoryService(ArticleRepository articleRepo, StockBatchRepository batchRepo, StockMovementRepository moveRepo) {
        this.articleRepo = articleRepo;
        this.batchRepo = batchRepo;
        this.moveRepo = moveRepo;
    }

    public List<Article> getArticles(String search) {
        if (search == null || search.isBlank()) return articleRepo.findAll();
        return articleRepo.searchByName(search);
    }

    public Optional<Article> getArticle(Long id) { return articleRepo.findById(id); }

    public Article createArticle(Article a) { a.setTotalStock(0); return articleRepo.save(a); }

    public Article updateArticle(Long id, Article dto) {
        return articleRepo.findById(id).map(a -> {
            a.setName(dto.getName());
            a.setDescription(dto.getDescription());
            a.setMinStock(dto.getMinStock());
            return articleRepo.save(a);
        }).orElseThrow(() -> new NoSuchElementException("Article not found"));
    }

    public void deleteArticle(Long id) { articleRepo.deleteById(id); }

    public List<Article> getLowStock() { return articleRepo.findLowStock(); }

    @Transactional
    public void addStock(Long articleId, int qty, BigDecimal price, String username) {
        Article a = articleRepo.findById(articleId).orElseThrow(() -> new NoSuchElementException("Article not found"));
        StockBatch batch = new StockBatch(qty, price);
        a.addBatch(batch);
        a.setTotalStock(a.getTotalStock() + qty);
        StockMovement m = new StockMovement(MovementType.IN, qty, username);
        a.addMovement(m);
        articleRepo.save(a);
    }

    @Transactional
    public void removeStock(Long articleId, int qty, String username) {
        Article a = articleRepo.findById(articleId).orElseThrow(() -> new NoSuchElementException("Article not found"));
        if (a.getTotalStock() < qty) throw new IllegalArgumentException("Insufficient stock");

        List<StockBatch> batches = batchRepo.findByArticleOrderByEntryTimeAsc(a);
        int toRemove = qty;
        for (StockBatch b : batches) {
            if (toRemove <= 0) break;
            int available = b.getQuantity();
            if (available > toRemove) {
                b.setQuantity(available - toRemove);
                toRemove = 0;
            } else {
                toRemove -= available;
                a.removeBatch(b);
                batchRepo.delete(b);
            }
        }
        a.setTotalStock(a.getTotalStock() - qty);
        StockMovement m = new StockMovement(MovementType.OUT, qty, username);
        a.addMovement(m);
        articleRepo.save(a);
    }

    public BigDecimal getTotalInventoryValue() {
        return batchRepo.findAll().stream()
                .map(b -> b.getPurchasePrice().multiply(BigDecimal.valueOf(b.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Map<String, Object>> getTopSelling() {
        // Sum OUT movements per article
        Map<Long, Integer> sold = new HashMap<>();
        for (StockMovement m : moveRepo.findByType(MovementType.OUT)) {
            Long id = m.getArticle().getId();
            sold.put(id, sold.getOrDefault(id, 0) + m.getQuantity());
        }
        // Join with article names
        return sold.entrySet().stream()
                .sorted((e1, e2) -> Integer.compare(e2.getValue(), e1.getValue()))
                .map(e -> {
                    Article a = articleRepo.findById(e.getKey()).orElse(null);
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("articleId", e.getKey());
                    row.put("articleName", a != null ? a.getName() : "Unknown");
                    row.put("soldQuantity", e.getValue());
                    return row;
                })
                .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getAgingBatches() {
        return batchRepo.findAll().stream()
                .sorted(Comparator.comparing(StockBatch::getEntryTime))
                .map(b -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("articleId", b.getArticle().getId());
                    row.put("articleName", b.getArticle().getName());
                    row.put("quantity", b.getQuantity());
                    row.put("entryTime", b.getEntryTime().toString());
                    long days = Duration.between(b.getEntryTime(), LocalDateTime.now()).toDays();
                    row.put("ageDays", days);
                    return row;
                })
                .collect(Collectors.toList());
    }
}
