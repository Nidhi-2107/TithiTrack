package com.tithitrack.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RenewDocumentRequest {

    @NotNull(message = "New issue date is required")
    private LocalDate issueDate;

    @NotNull(message = "New expiry date is required")
    private LocalDate expiryDate;
}
