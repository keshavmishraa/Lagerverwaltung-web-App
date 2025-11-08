package com.example.lagerverwaltung.models;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private int minStock;
    private int totalStock;

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockBatch> batches = new ArrayList<>();

    @OneToMany(mappedBy = "article", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<StockMovement> movements = new ArrayList<>();

    public Article() {}

    public Article(String name, String description, int minStock) {
        this.name = name;
        this.description = description;
        this.minStock = minStock;
        this.totalStock = 0;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) { this.minStock = minStock; }
    public int getTotalStock() { return totalStock; }
    public void setTotalStock(int totalStock) { this.totalStock = totalStock; }

    public List<StockBatch> getBatches() { return batches; }
    public List<StockMovement> getMovements() { return movements; }

    public void addBatch(StockBatch batch) {
        batches.add(batch);
        batch.setArticle(this);
    }

    public void removeBatch(StockBatch batch) {
        batches.remove(batch);
        batch.setArticle(null);
    }

    public void addMovement(StockMovement m) {
        movements.add(m);
        m.setArticle(this);
    }
}
