package com.smarthome.scheduler;

import com.smarthome.service.SmartHomeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;

/**
 * Performs the annual system update on 1 January at 01:00 local time.
 *
 * <p>Spring's {@code @Scheduled} cron expression runs in UTC by default.
 * The {@code zone} attribute overrides this with the configured local timezone
 * (default: {@code America/Toronto}), which matches the requirement that the
 * update fires at <em>local</em> 01:00.
 *
 * <p>Cron field order: {@code second minute hour day-of-month month day-of-week}
 * <pre>
 *   0  0  1  1  1  *
 *   │  │  │  │  │  └── any day of week
 *   │  │  │  │  └───── January (month 1)
 *   │  │  │  └──────── 1st day of the month
 *   │  │  └─────────── 01:00
 *   │  └────────────── minute 0
 *   └───────────────── second 0
 * </pre>
 */
@Component
public class SystemUpdateScheduler {

    private static final Logger log = LoggerFactory.getLogger(SystemUpdateScheduler.class);

    private final SmartHomeService smartHomeService;
    private final String timezone;

    public SystemUpdateScheduler(
            SmartHomeService smartHomeService,
            @Value("${smarthome.scheduler.timezone:America/Toronto}") String timezone) {
        this.smartHomeService = smartHomeService;
        this.timezone         = timezone;
    }

    /**
     * Annual system update – runs every January 1st at 01:00 in the configured
     * local timezone.  The only action is to turn off all registered appliances.
     */
    @Scheduled(cron = "0 0 1 1 1 *", zone = "${smarthome.scheduler.timezone:America/Toronto}")
    public void performAnnualSystemUpdate() {
        ZonedDateTime now = ZonedDateTime.now(java.time.ZoneId.of(timezone));
        log.info("=== Annual system update started at {} ===", now);
        smartHomeService.turnOffAll();
        log.info("=== Annual system update complete – all appliances powered off ===");
    }
}
