package com.tithitrack.controller;

import com.tithitrack.dto.DashboardResponse;
import com.tithitrack.dto.DocumentResponse;
import com.tithitrack.entity.User;
import com.tithitrack.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Dashboard statistics and document summaries")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get dashboard summary statistics and recent/upcoming/overdue lists")
    public ResponseEntity<DashboardResponse> getSummary(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dashboardService.getSummary(user));
    }

    @GetMapping("/upcoming")
    @Operation(summary = "Get all non-expired documents sorted by expiry date")
    public ResponseEntity<List<DocumentResponse>> getUpcoming(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dashboardService.getUpcoming(user));
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get all expired documents")
    public ResponseEntity<List<DocumentResponse>> getOverdue(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(dashboardService.getOverdue(user));
    }
}
