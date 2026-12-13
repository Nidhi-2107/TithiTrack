package com.tithitrack.dto;

import com.tithitrack.entity.DocumentCategory;
import com.tithitrack.entity.DocumentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private String title;
    private DocumentCategory category;
    private String categoryDisplayName;
    private String documentNumber;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String notes;
    private DocumentStatus status;
    private long daysRemaining;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
