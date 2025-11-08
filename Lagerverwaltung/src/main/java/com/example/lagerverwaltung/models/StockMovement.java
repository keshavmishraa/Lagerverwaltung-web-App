package com.example.lagerverwaltung.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Article article;

    @Enumerated(EnumType.STRING)
    private MovementType type;

    private int quantity;
    private LocalDateTime movementTime = LocalDateTime.now();
    private String username;

    public StockMovement() {}

    public StockMovement(MovementType type, int quantity, String username) {
        this.type = type;
        this.quantity = quantity;
        this.username = username;
    }

    public Long getId() { return id; }
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }
    public MovementType getType() { return type; }
    public void setType(MovementType type) { this.type = type; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public LocalDateTime getMovementTime() { return movementTime; }
    public void setMovementTime(LocalDateTime movementTime) { this.movementTime = movementTime; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
