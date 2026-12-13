package com.tithitrack.dto;

import com.tithitrack.entity.DocumentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class DocumentRequest {

    @NotBlank(message = "Document title is required")
    @Size(max = 150, message = "Title must not exceed 150 characters")
    private String title;

    @NotNull(message = "Document category is required")
    private DocumentCategory category;

    @Size(max = 100, message = "Document number must not exceed 100 characters")
    private String documentNumber;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    @Size(max = 2000, message = "Notes must not exceed 2000 characters")
    private String notes;
}
