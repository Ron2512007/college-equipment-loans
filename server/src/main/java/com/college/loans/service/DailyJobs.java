package com.college.loans.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Work that runs by itself, by the clock. */
@Component
@RequiredArgsConstructor
public class DailyJobs {

    private final LoanService loanService;
    private final NotificationService notificationService;

    /** S1.3: five minutes after the warehouse closes, Sunday to Thursday. */
    @Scheduled(cron = "0 5 20 * * SUN-THU", zone = "Asia/Jerusalem")
    public void cancelUncollected() {
        loanService.cancelUncollected();
    }

    /** U3: every morning at 08:00. */
    @Scheduled(cron = "0 0 8 * * *", zone = "Asia/Jerusalem")
    public void sendReminders() {
        notificationService.sendDailyReminders();
    }
}
