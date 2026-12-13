package com.tithitrack.service;

import com.tithitrack.dto.DocumentRequest;
import com.tithitrack.dto.DocumentResponse;
import com.tithitrack.dto.PagedResponse;
import com.tithitrack.dto.RenewDocumentRequest;
import com.tithitrack.entity.Document;
import com.tithitrack.entity.DocumentCategory;
import com.tithitrack.entity.DocumentStatus;
import com.tithitrack.entity.User;
import com.tithitrack.exception.BadRequestException;
import com.tithitrack.exception.ResourceNotFoundException;
import com.tithitrack.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    public static final ZoneId APP_ZONE = ZoneId.of("Asia/Kolkata");
    public static final int EXPIRING_SOON_DAYS = 30;

    private final DocumentRepository documentRepository;

    @Transactional
    public DocumentResponse createDocument(User user, DocumentRequest request) {
        validateDates(request.getIssueDate(), request.getExpiryDate());

        Document document = Document.builder()
                .user(user)
                .title(request.getTitle().trim())
                .category(request.getCategory())
                .documentNumber(trimToNull(request.getDocumentNumber()))
                .issueDate(request.getIssueDate())
                .expiryDate(request.getExpiryDate())
                .notes(trimToNull(request.getNotes()))
                .build();

        Document saved = documentRepository.save(document);
        log.info("Created document id={} for user id={}", saved.getId(), user.getId());
        return toResponse(saved, today());
    }

    @Transactional(readOnly = true)
    public PagedResponse<DocumentResponse> getDocuments(
            User user,
            DocumentCategory category,
            DocumentStatus status,
            String search,
            String sortBy,
            String direction,
            int page,
            int size) {

        LocalDate today = today();
        List<DocumentResponse> filtered = documentRepository.findByUserId(user.getId()).stream()
                .map(doc -> toResponse(doc, today))
                .filter(doc -> category == null || doc.getCategory() == category)
                .filter(doc -> status == null || doc.getStatus() == status)
                .filter(doc -> search == null || search.isBlank()
                        || doc.getTitle().toLowerCase().contains(search.trim().toLowerCase())
                        || (doc.getDocumentNumber() != null
                        && doc.getDocumentNumber().toLowerCase().contains(search.trim().toLowerCase())))
                .sorted(buildComparator(sortBy, direction))
                .toList();

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        int fromIndex = safePage * safeSize;
        List<DocumentResponse> pageContent = fromIndex >= filtered.size()
                ? List.of()
                : filtered.subList(fromIndex, Math.min(fromIndex + safeSize, filtered.size()));

        int totalPages = (int) Math.ceil((double) filtered.size() / safeSize);

        return PagedResponse.<DocumentResponse>builder()
                .content(pageContent)
                .page(safePage)
                .size(safeSize)
                .totalElements(filtered.size())
                .totalPages(totalPages)
                .build();
    }

    @Transactional(readOnly = true)
    public DocumentResponse getDocumentById(User user, Long id) {
        Document document = findOwnedDocument(user, id);
        return toResponse(document, today());
    }

    @Transactional
    public DocumentResponse updateDocument(User user, Long id, DocumentRequest request) {
        validateDates(request.getIssueDate(), request.getExpiryDate());
        Document document = findOwnedDocument(user, id);

        document.setTitle(request.getTitle().trim());
        document.setCategory(request.getCategory());
        document.setDocumentNumber(trimToNull(request.getDocumentNumber()));
        document.setIssueDate(request.getIssueDate());
        document.setExpiryDate(request.getExpiryDate());
        document.setNotes(trimToNull(request.getNotes()));

        Document updated = documentRepository.save(document);
        log.info("Updated document id={} for user id={}", updated.getId(), user.getId());
        return toResponse(updated, today());
    }

    @Transactional
    public DocumentResponse renewDocument(User user, Long id, RenewDocumentRequest request) {
        validateDates(request.getIssueDate(), request.getExpiryDate());
        Document document = findOwnedDocument(user, id);

        document.setIssueDate(request.getIssueDate());
        document.setExpiryDate(request.getExpiryDate());

        Document renewed = documentRepository.save(document);
        log.info("Renewed document id={} with new expiryDate={} for user id={}",
                renewed.getId(), renewed.getExpiryDate(), user.getId());
        return toResponse(renewed, today());
    }

    @Transactional
    public void deleteDocument(User user, Long id) {
        Document document = findOwnedDocument(user, id);
        documentRepository.delete(document);
        log.info("Deleted document id={} for user id={}", id, user.getId());
    }

    public DocumentStatus calculateStatus(LocalDate expiryDate, LocalDate today) {
        if (expiryDate.isBefore(today)) {
            return DocumentStatus.EXPIRED;
        }
        long daysRemaining = ChronoUnit.DAYS.between(today, expiryDate);
        if (daysRemaining <= EXPIRING_SOON_DAYS) {
            return DocumentStatus.EXPIRING_SOON;
        }
        return DocumentStatus.ACTIVE;
    }

    public DocumentResponse toResponse(Document doc, LocalDate today) {
        DocumentStatus status = calculateStatus(doc.getExpiryDate(), today);
        long daysRemaining = ChronoUnit.DAYS.between(today, doc.getExpiryDate());
        return DocumentResponse.builder()
                .id(doc.getId())
                .title(doc.getTitle())
                .category(doc.getCategory())
                .categoryDisplayName(doc.getCategory().getDisplayName())
                .documentNumber(doc.getDocumentNumber())
                .issueDate(doc.getIssueDate())
                .expiryDate(doc.getExpiryDate())
                .notes(doc.getNotes())
                .status(status)
                .daysRemaining(daysRemaining)
                .createdAt(doc.getCreatedAt())
                .updatedAt(doc.getUpdatedAt())
                .build();
    }

    private Document findOwnedDocument(User user, Long id) {
        return documentRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + id));
    }

    private void validateDates(LocalDate issueDate, LocalDate expiryDate) {
        if (expiryDate.isBefore(issueDate)) {
            throw new BadRequestException("Expiry date cannot be earlier than issue date");
        }
    }

    private Comparator<DocumentResponse> buildComparator(String sortBy, String direction) {
        Comparator<DocumentResponse> comparator;
        if ("createdAt".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(DocumentResponse::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
        } else if ("title".equalsIgnoreCase(sortBy)) {
            comparator = Comparator.comparing(DocumentResponse::getTitle, String.CASE_INSENSITIVE_ORDER);
        } else {
            comparator = Comparator.comparing(DocumentResponse::getExpiryDate);
        }
        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        }
        return comparator;
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public LocalDate today() {
        return LocalDate.now(APP_ZONE);
    }
}
