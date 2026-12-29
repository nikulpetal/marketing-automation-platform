package com.marketing.service;

import com.marketing.dto.CampaignDto;
import com.marketing.model.Contact;
import com.marketing.repository.CampaignRepository;
import com.marketing.repository.ContactRepository;
import com.marketing.util.CampaignStatus;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Collects all numbers shown on the analytics dashboard. */
@Service
public class AnalyticsService {

    private final ContactRepository contactRepository;
    private final CampaignRepository campaignRepository;
    private final CampaignService campaignService;
    private final ScoringService scoringService;

    public AnalyticsService(ContactRepository contactRepository,
                            CampaignRepository campaignRepository,
                            CampaignService campaignService,
                            ScoringService scoringService) {
        this.contactRepository = contactRepository;
        this.campaignRepository = campaignRepository;
        this.campaignService = campaignService;
        this.scoringService = scoringService;
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> m = new LinkedHashMap<>();
        List<Contact> contacts = contactRepository.findAll();
        List<CampaignDto> campaigns = campaignService.findAllDtos();
        List<CampaignDto> done = campaigns.stream()
                .filter(c -> CampaignStatus.COMPLETED.equals(c.getStatus()) && c.getSent() > 0).toList();

        m.put("totalContacts", contacts.size());
        m.put("totalCampaigns", campaigns.size());
        m.put("scheduledCampaigns", campaignRepository.countByStatus(CampaignStatus.SCHEDULED));
        m.put("avgOpenRate", done.stream().mapToDouble(CampaignDto::getOpenRate).average().orElse(0));
        m.put("avgClickRate", done.stream().mapToDouble(CampaignDto::getClickRate).average().orElse(0));
        m.put("avgLeadScore", contacts.stream().mapToInt(Contact::getLeadScore).average().orElse(0));

        int hot = scoringService.getHot();
        int warm = scoringService.getWarm();
        m.put("hotLeads", contactRepository.countByLeadScoreGreaterThanEqual(hot));
        m.put("warmLeads", contactRepository.countByLeadScoreBetween(warm, hot - 1));
        m.put("coldLeads", contactRepository.countByLeadScoreLessThan(warm));

        m.put("chartLabels", done.stream().map(CampaignDto::getName).collect(Collectors.joining("|")));
        m.put("chartOpen", done.stream().map(c -> String.format(java.util.Locale.US, "%.1f", c.getOpenRate()))
                .collect(Collectors.joining(",")));
        m.put("chartClick", done.stream().map(c -> String.format(java.util.Locale.US, "%.1f", c.getClickRate()))
                .collect(Collectors.joining(",")));
        m.put("recentCampaigns", campaigns.stream().limit(5).toList());
        return m;
    }
}
