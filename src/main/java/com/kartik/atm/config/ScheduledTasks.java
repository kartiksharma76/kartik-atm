package com.kartik.atm.config;

import com.kartik.atm.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledTasks {
    @Autowired private AccountService accountService;

    // Reset daily withdrawal limits at midnight every day
    @Scheduled(cron = "0 0 0 * * *")
    public void resetDailyWithdrawalLimits() {
        accountService.resetDailyLimits();
        System.out.println("[KartikATM] Daily withdrawal limits reset at midnight.");
    }
}
