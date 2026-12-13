package com.tithitrack.scheduler;

import com.tithitrack.service.ReminderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiryReminderScheduler {

    private final ReminderService reminderService;

    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    public void runDailyExpiryReminders() {
        log.info("Starting scheduled daily expiry reminder job (Asia/Kolkata 09:00)");
        int sent = reminderService.processDueReminders();
        log.info("Finished scheduled daily expiry reminder job. Sent={}", sent);
    }
}
