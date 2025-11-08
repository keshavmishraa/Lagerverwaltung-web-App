package com.example.lagerverwaltung.repositories;

import com.example.lagerverwaltung.models.Article;
import com.example.lagerverwaltung.models.StockBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockBatchRepository extends JpaRepository<StockBatch, Long> {
    List<StockBatch> findByArticleOrderByEntryTimeAsc(Article article);
}
