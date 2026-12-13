package com.tithitrack.repository;

import com.tithitrack.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByUserId(Long userId);

    Optional<Document> findByIdAndUserId(Long id, Long userId);

    @Query("SELECT d FROM Document d JOIN FETCH d.user WHERE d.expiryDate IN :targetDates")
    List<Document> findByExpiryDateInWithUser(@Param("targetDates") List<LocalDate> targetDates);
}
