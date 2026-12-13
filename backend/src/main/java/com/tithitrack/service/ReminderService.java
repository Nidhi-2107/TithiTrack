package com.tithitrack.service;

import com.tithitrack.dto.DocumentResponse;
import com.tithitrack.dto.ReminderResponse;
import com.tithitrack.entity.Document;
import com.tithitrack.entity.ReminderLog;
import com.tithitrack.entity.ReminderStatus;
import com.tithitrack.entity.User;
import com.tithitrack.repository.DocumentRepository;
import com.tithitrack.repository.ReminderLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderService {

    public static final List<Integer> REMINDER_DAYS = List.of(30, 7, 1);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy");

    private final DocumentRepository documentRepository;
    private final ReminderLogRepository reminderLogRepository;
    private final DocumentService documentService;
    private final EmailService emailService;

    @Value("${app.email.frontend-login-url:http://localhost:5173/login}")
    private String frontendLoginUrl;

    @Transactional
    public int processDueReminders() {
        LocalDate today = documentService.today();
        List<LocalDate> targetDates = REMINDER_DAYS.stream()
                .map(today::plusDays)
                .toList();

        List<Document> dueDocuments = documentRepository.findByExpiryDateInWithUser(targetDates);
        int sentCount = 0;

        for (Document doc : dueDocuments) {
            int daysRemaining = (int) ChronoUnit.DAYS.between(today, doc.getExpiryDate());
            if (!REMINDER_DAYS.contains(daysRemaining)) {
                continue;
            }

            Optional<ReminderLog> existingOpt = reminderLogRepository
                    .findByDocumentIdAndDaysBeforeAndExpiryDate(doc.getId(), daysRemaining, doc.getExpiryDate());

            if (existingOpt.isPresent() && existingOpt.get().getStatus() == ReminderStatus.SENT) {
                continue;
            }

            ReminderLog logEntry = existingOpt.orElseGet(() -> ReminderLog.builder()
                    .document(doc)
                    .daysBefore(daysRemaining)
                    .expiryDate(doc.getExpiryDate())
                    .build());

            try {
                String subject = buildSubject(doc, daysRemaining);
                String body = buildHtmlBody(doc, daysRemaining);
                emailService.sendHtmlEmail(doc.getUser().getEmail(), subject, body);

                logEntry.setStatus(ReminderStatus.SENT);
                logEntry.setSentAt(LocalDateTime.now());
                logEntry.setErrorMessage(null);
                reminderLogRepository.save(logEntry);
                sentCount++;
            } catch (Exception ex) {
                log.error("Failed to send reminder for documentId={} daysBefore={}: {}",
                        doc.getId(), daysRemaining, ex.getMessage());
                logEntry.setStatus(ReminderStatus.FAILED);
                logEntry.setSentAt(LocalDateTime.now());
                logEntry.setErrorMessage(truncate(ex.getMessage(), 1000));
                reminderLogRepository.save(logEntry);
            }
        }

        log.info("Reminder processing completed for date={}. Emails sent={}", today, sentCount);
        return sentCount;
    }

    @Transactional(readOnly = true)
    public List<ReminderResponse> getReminderHistory(User user) {
        return reminderLogRepository.findByUserIdOrderBySentAtDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getUpcomingReminders(User user) {
        LocalDate today = documentService.today();
        return documentRepository.findByUserId(user.getId()).stream()
                .map(doc -> documentService.toResponse(doc, today))
                .filter(d -> d.getDaysRemaining() >= 0 && d.getDaysRemaining() <= 30)
                .sorted((a, b) -> Long.compare(a.getDaysRemaining(), b.getDaysRemaining()))
                .toList();
    }

    private ReminderResponse toResponse(ReminderLog logEntry) {
        Document doc = logEntry.getDocument();
        return ReminderResponse.builder()
                .id(logEntry.getId())
                .documentId(doc.getId())
                .documentTitle(doc.getTitle())
                .category(doc.getCategory())
                .categoryDisplayName(doc.getCategory().getDisplayName())
                .daysBefore(logEntry.getDaysBefore())
                .expiryDate(logEntry.getExpiryDate())
                .sentAt(logEntry.getSentAt())
                .status(logEntry.getStatus())
                .errorMessage(logEntry.getErrorMessage())
                .build();
    }

    private String buildSubject(Document doc, int daysRemaining) {
        String dayLabel = daysRemaining == 1 ? "1 Day" : daysRemaining + " Days";
        return "Your " + doc.getTitle() + " Expires in " + dayLabel;
    }

    private String buildHtmlBody(Document doc, int daysRemaining) {
        String dayLabel = daysRemaining == 1 ? "1 day" : daysRemaining + " days";
        String formattedDate = doc.getExpiryDate().format(DATE_FORMATTER);
        return """
                <!DOCTYPE html>
                <html>
                <body style="margin:0;padding:0;background-color:#f6f8fc;font-family:Arial,Helvetica,sans-serif;color:#1e293b;">
                  <table width="100%%" cellpadding="0" cellspacing="0" style="padding:32px 16px;">
                    <tr>
                      <td align="center">
                        <table width="560" cellpadding="0" cellspacing="0" style="background:#ffffff;border-radius:12px;border:1px solid #e2e8f0;overflow:hidden;">
                          <tr>
                            <td style="background:#2d3a6e;padding:24px 32px;color:#ffffff;">
                              <h1 style="margin:0;font-size:20px;font-weight:700;">TithiTrack</h1>
                              <p style="margin:4px 0 0;font-size:12px;color:#cbd5e1;">Never miss a date. Never miss a renewal.</p>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:32px;">
                              <p style="margin:0 0 16px;font-size:15px;">Hi <strong>%s</strong>,</p>
                              <p style="margin:0 0 20px;font-size:15px;line-height:1.5;">
                                This is an automated reminder that your document is expiring in <strong>%s</strong>.
                              </p>
                              <table width="100%%" cellpadding="12" cellspacing="0" style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:8px;margin-bottom:24px;">
                                <tr>
                                  <td style="font-size:13px;color:#64748b;width:140px;">Document</td>
                                  <td style="font-size:14px;font-weight:600;color:#0f172a;">%s</td>
                                </tr>
                                <tr>
                                  <td style="font-size:13px;color:#64748b;">Category</td>
                                  <td style="font-size:14px;color:#0f172a;">%s</td>
                                </tr>
                                <tr>
                                  <td style="font-size:13px;color:#64748b;">Expiry Date</td>
                                  <td style="font-size:14px;font-weight:600;color:#b91c1c;">%s</td>
                                </tr>
                                <tr>
                                  <td style="font-size:13px;color:#64748b;">Days Remaining</td>
                                  <td style="font-size:14px;font-weight:600;color:#d97706;">%s</td>
                                </tr>
                              </table>
                              <p style="margin:0 0 24px;font-size:14px;line-height:1.5;color:#475569;">
                                Please renew your document before the expiry date and update its validity in TithiTrack.
                              </p>
                              <a href="%s" style="display:inline-block;background:#2d3a6e;color:#ffffff;text-decoration:none;padding:12px 24px;border-radius:8px;font-size:14px;font-weight:600;">
                                Log in to TithiTrack
                              </a>
                            </td>
                          </tr>
                          <tr>
                            <td style="padding:16px 32px;background:#f8fafc;border-top:1px solid #e2e8f0;font-size:12px;color:#94a3b8;">
                              Sent by TithiTrack Automated Reminder System
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                  </table>
                </body>
                </html>
                """.formatted(
                escapeHtml(doc.getUser().getName()),
                dayLabel,
                escapeHtml(doc.getTitle()),
                escapeHtml(doc.getCategory().getDisplayName()),
                formattedDate,
                dayLabel,
                frontendLoginUrl
        );
    }

    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String truncate(String value, int maxLen) {
        if (value == null) return null;
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }
}
