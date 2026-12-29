package com.marketing.service;

import com.marketing.model.Campaign;
import com.marketing.repository.CampaignRepository;
import com.marketing.util.CampaignStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** Background jobs: sends scheduled campaigns and applies lead score decay. */
@Service
public class CampaignScheduler {

    private final CampaignRepository campaignRepository;
    private final CampaignService campaignService;
    private final ScoringService scoringService;

    public CampaignScheduler(CampaignRepository campaignRepository,
                             CampaignService campaignService,
                             ScoringService scoringService) {
        this.campaignRepository = campaignRepository;
        this.campaignService = campaignService;
        this.scoringService = scoringService;
    }

    /** Every minute: send campaigns whose scheduled time has come. */
    @Scheduled(fixedRate = 60000)
    public void sendDueCampaigns() {
        for (Campaign c : campaignRepository.findByStatusAndScheduledAtBefore(
                CampaignStatus.SCHEDULED, LocalDateTime.now())) {
            campaignService.send(c);
        }
    }

    /** Every night at 3 AM: inactive contacts lose lead score. */
    @Scheduled(cron = "0 0 3 * * *")
    public void decayScores() {
        scoringService.decay();
    }
}
