package com.miniarchiv.repository;

import com.miniarchiv.model.Category;
import com.miniarchiv.model.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    @Query("""
        SELECT DISTINCT d FROM Document d LEFT JOIN d.tags t WHERE
        (:search IS NULL OR :search = '' OR
         LOWER(d.title) LIKE LOWER(CONCAT('%', :search, '%')) OR
         LOWER(d.description) LIKE LOWER(CONCAT('%', :search, '%')))
        AND (:category IS NULL OR d.category = :category)
        AND (:tag IS NULL OR :tag = '' OR t = :tag)
        """)
    Page<Document> search(
        @Param("search") String search,
        @Param("category") Category category,
        @Param("tag") String tag,
        Pageable pageable
    );
}