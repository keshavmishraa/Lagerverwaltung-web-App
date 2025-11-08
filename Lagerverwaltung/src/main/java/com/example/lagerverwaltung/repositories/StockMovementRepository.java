package com.example.lagerverwaltung.repositories;

import com.example.lagerverwaltung.models.Article;
import com.example.lagerverwaltung.models.StockMovement;
import com.example.lagerverwaltung.models.MovementType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByArticleAndType(Article article, MovementType type);
    List<StockMovement> findByType(MovementType type);
}
