package com.tithitrack.dto;

import com.tithitrack.entity.DocumentCategory;
import com.tithitrack.entity.ReminderStatus;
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
public class ReminderResponse {
    private Long id;
    private Long documentId;
    private String documentTitle;
    private DocumentCategory category;
    private String categoryDisplayName;
    private Integer daysBefore;
    private LocalDate expiryDate;
    private LocalDateTime sentAt;
    private ReminderStatus status;
    private String errorMessage;
}
