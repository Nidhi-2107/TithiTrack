package com.tithitrack.service;

import com.tithitrack.dto.DocumentRequest;
import com.tithitrack.dto.DocumentResponse;
import com.tithitrack.entity.Document;
import com.tithitrack.entity.DocumentCategory;
import com.tithitrack.entity.DocumentStatus;
import com.tithitrack.entity.User;
import com.tithitrack.exception.BadRequestException;
import com.tithitrack.exception.ResourceNotFoundException;
import com.tithitrack.repository.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock private DocumentRepository documentRepository;
    @InjectMocks private DocumentService documentService;

    private final User user = User.builder().id(1L).name("Rohan").email("rohan@example.com").build();

    @Test
    void calculateStatus_returnsCorrectStatuses() {
        LocalDate today = LocalDate.of(2026, 5, 1);
        assertThat(documentService.calculateStatus(LocalDate.of(2026, 4, 30), today))
                .isEqualTo(DocumentStatus.EXPIRED);
        assertThat(documentService.calculateStatus(LocalDate.of(2026, 5, 1), today))
                .isEqualTo(DocumentStatus.EXPIRING_SOON);
        assertThat(documentService.calculateStatus(LocalDate.of(2026, 5, 31), today))
                .isEqualTo(DocumentStatus.EXPIRING_SOON);
        assertThat(documentService.calculateStatus(LocalDate.of(2026, 6, 1), today))
                .isEqualTo(DocumentStatus.ACTIVE);
    }

    @Test
    void createDocument_invalidDates_throwsBadRequest() {
        DocumentRequest req = new DocumentRequest();
        req.setTitle("Passport");
        req.setCategory(DocumentCategory.PASSPORT);
        req.setIssueDate(LocalDate.of(2026, 5, 10));
        req.setExpiryDate(LocalDate.of(2026, 5, 1));

        assertThatThrownBy(() -> documentService.createDocument(user, req))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void createDocument_success() {
        DocumentRequest req = new DocumentRequest();
        req.setTitle("Passport");
        req.setCategory(DocumentCategory.PASSPORT);
        req.setIssueDate(LocalDate.now().minusYears(1));
        req.setExpiryDate(LocalDate.now().plusYears(5));

        when(documentRepository.save(any(Document.class))).thenAnswer(inv -> {
            Document d = inv.getArgument(0);
            d.setId(10L);
            return d;
        });

        DocumentResponse res = documentService.createDocument(user, req);
        assertThat(res.getId()).isEqualTo(10L);
        assertThat(res.getStatus()).isEqualTo(DocumentStatus.ACTIVE);
    }

    @Test
    void getDocumentById_notOwned_throwsNotFound() {
        when(documentRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> documentService.getDocumentById(user, 99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
