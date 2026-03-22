package org.backend.bbms.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class SchedulingConfig {
    // Configuration for scheduled jobs
    // Jobs are defined in service classes using @Scheduled annotation
}
