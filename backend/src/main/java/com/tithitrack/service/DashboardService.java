package com.tithitrack.service;

import com.tithitrack.dto.DashboardResponse;
import com.tithitrack.dto.DocumentResponse;
import com.tithitrack.entity.DocumentStatus;
import com.tithitrack.entity.User;
import com.tithitrack.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DocumentRepository documentRepository;
    private final DocumentService documentService;

    @Transactional(readOnly = true)
    public DashboardResponse getSummary(User user) {
        LocalDate today = documentService.today();
        List<DocumentResponse> allDocs = documentRepository.findByUserId(user.getId()).stream()
                .map(doc -> documentService.toResponse(doc, today))
                .toList();

        long active = allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.ACTIVE).count();
        long expiringSoon = allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.EXPIRING_SOON).count();
        long expired = allDocs.stream().filter(d -> d.getStatus() == DocumentStatus.EXPIRED).count();

        List<DocumentResponse> upcoming = allDocs.stream()
                .filter(d -> d.getStatus() != DocumentStatus.EXPIRED)
                .sorted(Comparator.comparing(DocumentResponse::getExpiryDate))
                .limit(5)
                .toList();

        List<DocumentResponse> recent = allDocs.stream()
                .sorted(Comparator.comparing(DocumentResponse::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .toList();

        List<DocumentResponse> overdue = allDocs.stream()
                .filter(d -> d.getStatus() == DocumentStatus.EXPIRED)
                .sorted(Comparator.comparing(DocumentResponse::getExpiryDate).reversed())
                .limit(5)
                .toList();

        return DashboardResponse.builder()
                .totalDocuments(allDocs.size())
                .activeDocuments(active)
                .expiringSoonDocuments(expiringSoon)
                .expiredDocuments(expired)
                .upcomingExpirations(upcoming)
                .recentDocuments(recent)
                .overdueDocuments(overdue)
                .build();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getUpcoming(User user) {
        LocalDate today = documentService.today();
        return documentRepository.findByUserId(user.getId()).stream()
                .map(doc -> documentService.toResponse(doc, today))
                .filter(d -> d.getStatus() != DocumentStatus.EXPIRED)
                .sorted(Comparator.comparing(DocumentResponse::getExpiryDate))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getOverdue(User user) {
        LocalDate today = documentService.today();
        return documentRepository.findByUserId(user.getId()).stream()
                .map(doc -> documentService.toResponse(doc, today))
                .filter(d -> d.getStatus() == DocumentStatus.EXPIRED)
                .sorted(Comparator.comparing(DocumentResponse::getExpiryDate).reversed())
                .toList();
    }
}
