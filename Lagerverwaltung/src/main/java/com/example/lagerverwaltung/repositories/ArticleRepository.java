package com.example.lagerverwaltung.repositories;

import com.example.lagerverwaltung.models.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArticleRepository extends JpaRepository<Article, Long> {
    @Query("SELECT a FROM Article a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :q, '%'))")
    List<Article> searchByName(@Param("q") String q);

    @Query("SELECT a FROM Article a WHERE a.totalStock < a.minStock")
    List<Article> findLowStock();
}
