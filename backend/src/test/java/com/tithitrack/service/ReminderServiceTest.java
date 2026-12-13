package com.tithitrack.service;

import com.tithitrack.entity.*;
import com.tithitrack.repository.DocumentRepository;
import com.tithitrack.repository.ReminderLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock private DocumentRepository documentRepository;
    @Mock private ReminderLogRepository reminderLogRepository;
    @Mock private DocumentService documentService;
    @Mock private EmailService emailService;

    @InjectMocks private ReminderService reminderService;

    @Test
    void processDueReminders_skipsAlreadySent_andRetriesFailed() {
        LocalDate today = LocalDate.of(2026, 5, 1);
        when(documentService.today()).thenReturn(today);

        User user = User.builder().id(1L).name("Rohan").email("rohan@example.com").build();
        Document docSent = Document.builder()
                .id(1L).user(user).title("Insurance")
                .category(DocumentCategory.VEHICLE_INSURANCE)
                .issueDate(today.minusYears(1)).expiryDate(today.plusDays(7))
                .build();
        Document docFailed = Document.builder()
                .id(2L).user(user).title("PUC")
                .category(DocumentCategory.PUC_CERTIFICATE)
                .issueDate(today.minusMonths(6)).expiryDate(today.plusDays(1))
                .build();

        when(documentRepository.findByExpiryDateInWithUser(any())).thenReturn(List.of(docSent, docFailed));

        ReminderLog sentLog = ReminderLog.builder().id(10L).status(ReminderStatus.SENT).build();
        ReminderLog failedLog = ReminderLog.builder().id(11L).status(ReminderStatus.FAILED).build();

        when(reminderLogRepository.findByDocumentIdAndDaysBeforeAndExpiryDate(1L, 7, docSent.getExpiryDate()))
                .thenReturn(Optional.of(sentLog));
        when(reminderLogRepository.findByDocumentIdAndDaysBeforeAndExpiryDate(2L, 1, docFailed.getExpiryDate()))
                .thenReturn(Optional.of(failedLog));

        int sent = reminderService.processDueReminders();

        assertThat(sent).isEqualTo(1);
        verify(emailService, times(1)).sendHtmlEmail(eq("rohan@example.com"), contains("PUC"), anyString());
        assertThat(failedLog.getStatus()).isEqualTo(ReminderStatus.SENT);
        verify(reminderLogRepository).save(failedLog);
    }

    @Test
    void processDueReminders_recordsFailureWhenEmailThrows() {
        LocalDate today = LocalDate.of(2026, 5, 1);
        when(documentService.today()).thenReturn(today);

        User user = User.builder().id(1L).name("Rohan").email("rohan@example.com").build();
        Document doc = Document.builder()
                .id(3L).user(user).title("Passport")
                .category(DocumentCategory.PASSPORT)
                .issueDate(today.minusYears(9)).expiryDate(today.plusDays(30))
                .build();

        when(documentRepository.findByExpiryDateInWithUser(any())).thenReturn(List.of(doc));
        when(reminderLogRepository.findByDocumentIdAndDaysBeforeAndExpiryDate(3L, 30, doc.getExpiryDate()))
                .thenReturn(Optional.empty());
        doThrow(new IllegalStateException("SMTP down")).when(emailService).sendHtmlEmail(any(), any(), any());

        int sent = reminderService.processDueReminders();

        assertThat(sent).isZero();
        verify(reminderLogRepository).save(argThat(log ->
                log.getStatus() == ReminderStatus.FAILED && "SMTP down".equals(log.getErrorMessage())));
    }
}
