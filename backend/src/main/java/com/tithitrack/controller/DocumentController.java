package com.tithitrack.controller;

import com.tithitrack.dto.DocumentRequest;
import com.tithitrack.dto.DocumentResponse;
import com.tithitrack.dto.PagedResponse;
import com.tithitrack.dto.RenewDocumentRequest;
import com.tithitrack.entity.DocumentCategory;
import com.tithitrack.entity.DocumentStatus;
import com.tithitrack.entity.User;
import com.tithitrack.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "Document CRUD, filtering, and renewal")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    @Operation(summary = "Create a new document")
    public ResponseEntity<DocumentResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody DocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentService.createDocument(user, request));
    }

    @GetMapping
    @Operation(summary = "List documents with optional search, category, status, sorting, and pagination")
    public ResponseEntity<PagedResponse<DocumentResponse>> list(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) DocumentCategory category,
            @RequestParam(required = false) DocumentStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "expiryDate") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(
                documentService.getDocuments(user, category, status, search, sortBy, direction, page, size)
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get document details by ID")
    public ResponseEntity<DocumentResponse> getById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(documentService.getDocumentById(user, id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing document")
    public ResponseEntity<DocumentResponse> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody DocumentRequest request) {
        return ResponseEntity.ok(documentService.updateDocument(user, id, request));
    }

    @PatchMapping("/{id}/renew")
    @Operation(summary = "Renew an existing document with new issue and expiry dates")
    public ResponseEntity<DocumentResponse> renew(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody RenewDocumentRequest request) {
        return ResponseEntity.ok(documentService.renewDocument(user, id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a document")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        documentService.deleteDocument(user, id);
        return ResponseEntity.noContent().build();
    }
}
