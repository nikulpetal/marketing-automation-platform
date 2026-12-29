package com.marketing.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on @Scheduled jobs (campaign scheduler, lead score decay). */
@Configuration
@EnableScheduling
public class AppConfig {
}
