package com.tithitrack.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private long totalDocuments;
    private long activeDocuments;
    private long expiringSoonDocuments;
    private long expiredDocuments;
    private List<DocumentResponse> upcomingExpirations;
    private List<DocumentResponse> recentDocuments;
    private List<DocumentResponse> overdueDocuments;
}
