package com.tithitrack.repository;

import com.tithitrack.entity.ReminderLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReminderLogRepository extends JpaRepository<ReminderLog, Long> {

    @Query("SELECT r FROM ReminderLog r WHERE r.document.id = :documentId AND r.daysBefore = :daysBefore AND r.expiryDate = :expiryDate")
    Optional<ReminderLog> findByDocumentIdAndDaysBeforeAndExpiryDate(
        @Param("documentId") Long documentId,
        @Param("daysBefore") Integer daysBefore,
        @Param("expiryDate") LocalDate expiryDate
    );

    @Query("SELECT r FROM ReminderLog r JOIN FETCH r.document d WHERE d.user.id = :userId ORDER BY r.sentAt DESC")
    List<ReminderLog> findByUserIdOrderBySentAtDesc(@Param("userId") Long userId);
}
