package com.tithitrack.controller;

import com.tithitrack.dto.DocumentResponse;
import com.tithitrack.dto.ReminderResponse;
import com.tithitrack.entity.User;
import com.tithitrack.exception.UnauthorizedAccessException;
import com.tithitrack.service.ReminderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
@Tag(name = "Reminders", description = "Reminder history, upcoming reminders, and scheduler trigger")
public class ReminderController {

    private final ReminderService reminderService;

    @Value("${app.scheduler.trigger-key:}")
    private String schedulerTriggerKey;

    @GetMapping
    @Operation(summary = "Get reminder history for the authenticated user")
    public ResponseEntity<List<ReminderResponse>> getAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(reminderService.getReminderHistory(user));
    }

    @GetMapping("/history")
    @Operation(summary = "Get reminder delivery history")
    public ResponseEntity<List<ReminderResponse>> getHistory(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(reminderService.getReminderHistory(user));
    }

    @GetMapping("/upcoming")
    @Operation(summary = "Get documents due for reminders within 30 days")
    public ResponseEntity<List<DocumentResponse>> getUpcoming(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(reminderService.getUpcomingReminders(user));
    }

    @PostMapping("/trigger")
    @Operation(summary = "Trigger due reminder processing (protected by X-Scheduler-Key)")
    public ResponseEntity<Map<String, Object>> triggerReminders(
            @RequestHeader(value = "X-Scheduler-Key", required = false) String key) {
        if (schedulerTriggerKey == null || schedulerTriggerKey.isBlank() || !schedulerTriggerKey.equals(key)) {
            throw new UnauthorizedAccessException("Invalid or missing scheduler trigger key");
        }
        int sent = reminderService.processDueReminders();
        return ResponseEntity.ok(Map.of("status", "completed", "emailsSent", sent));
    }
}
