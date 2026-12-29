package com.marketing.controller;

import com.marketing.model.Campaign;
import com.marketing.model.CampaignStats;
import com.marketing.model.Segment;
import com.marketing.service.CampaignService;
import com.marketing.service.SegmentService;
import com.marketing.service.TemplateService;
import com.marketing.util.CampaignStatus;
import com.marketing.util.EmailUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Controller
public class CampaignController {

    private final CampaignService campaignService;
    private final SegmentService segmentService;
    private final TemplateService templateService;

    public CampaignController(CampaignService campaignService,
                              SegmentService segmentService,
                              TemplateService templateService) {
        this.campaignService = campaignService;
        this.segmentService = segmentService;
        this.templateService = templateService;
    }

    @GetMapping("/campaigns")
    public String list(Model model) {
        model.addAttribute("campaigns", campaignService.findAllDtos());
        return "campaigns/list";
    }

    /** New campaign form. ?templateId=3 pre-fills subject and content from an email template. */
    @GetMapping("/campaigns/new")
    public String create(@RequestParam(required = false) Long templateId, Model model) {
        Campaign c = new Campaign();
        if (templateId != null) {
            templateService.find(templateId).ifPresent(t -> {
                c.setName(t.getName());
                c.setSubject(t.getSubject());
                c.setContent(t.getBody());
            });
        }
        fillForm(model, c);
        return "campaigns/create";
    }

    @GetMapping("/campaigns/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return campaignService.find(id).map(c -> {
            fillForm(model, c);
            return "campaigns/create";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Campaign not found");
            return "redirect:/campaigns";
        });
    }

    private void fillForm(Model model, Campaign c) {
        model.addAttribute("campaign", c);
        model.addAttribute("segments", segmentService.findAll());
        model.addAttribute("templates", templateService.findAll());
    }

    /** action = draft | schedule | send */
    @PostMapping("/campaigns/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam String name,
                       @RequestParam String subject,
                       @RequestParam(required = false) String subjectB,
                       @RequestParam(defaultValue = "false") boolean abTest,
                       @RequestParam String content,
                       @RequestParam(required = false) Long segmentId,
                       @RequestParam(required = false) String scheduledAt,
                       @RequestParam String action,
                       Authentication authentication,
                       RedirectAttributes ra) {
        Campaign c = id == null ? new Campaign() : campaignService.find(id).orElse(new Campaign());
        c.setName(name);
        c.setSubject(subject);
        c.setSubjectB(subjectB == null || subjectB.isBlank() ? null : subjectB);
        c.setAbTest(abTest && subjectB != null && !subjectB.isBlank());
        c.setContent(content);
        c.setSegment(segmentId == null ? null : segmentService.find(segmentId).orElse(null));
        c.setCreatedBy(authentication.getName());
        LocalDateTime when = null;
        if (scheduledAt != null && !scheduledAt.isBlank()) {
            when = LocalDateTime.parse(scheduledAt);
        }
        c.setScheduledAt(when);

        if ("schedule".equals(action)) {
            if (when == null) {
                ra.addFlashAttribute("error", "Please choose a date and time to schedule");
                return id == null ? "redirect:/campaigns/new" : "redirect:/campaigns/" + id + "/edit";
            }
            c.setStatus(CampaignStatus.SCHEDULED);
        } else if (!"send".equals(action)) {
            c.setStatus(CampaignStatus.DRAFT);
        }
        Campaign saved = campaignService.save(c);

        if ("send".equals(action)) {
            campaignService.send(saved);
            ra.addFlashAttribute("msg", "Campaign sent");
            return "redirect:/campaigns/" + saved.getId();
        }
        ra.addFlashAttribute("msg", "schedule".equals(action) ? "Campaign scheduled" : "Draft saved");
        return "redirect:/campaigns";
    }

    @GetMapping("/campaigns/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return campaignService.find(id).map(c -> {
            CampaignStats st = campaignService.statsOf(id);
            model.addAttribute("campaign", c);
            model.addAttribute("stats", st);
            if (c.isAbTest()) {
                double[] r = campaignService.abRates(st);
                model.addAttribute("openA", r[0]);
                model.addAttribute("openB", r[1]);
                model.addAttribute("clickA", r[2]);
                model.addAttribute("clickB", r[3]);
                model.addAttribute("winner", campaignService.abWinner(r));
            }
            return "campaigns/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Campaign not found");
            return "redirect:/campaigns";
        });
    }

    @PostMapping("/campaigns/{id}/send")
    public String send(@PathVariable Long id, RedirectAttributes ra) {
        campaignService.find(id).ifPresent(campaignService::send);
        ra.addFlashAttribute("msg", "Campaign sent");
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/pause")
    public String pause(@PathVariable Long id) {
        campaignService.pause(id);
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/resume")
    public String resume(@PathVariable Long id) {
        campaignService.resume(id);
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/simulate")
    public String simulate(@PathVariable Long id, RedirectAttributes ra) {
        int n = campaignService.simulateEngagement(id);
        ra.addFlashAttribute("msg", "Demo engagement added: " + n + " opens/clicks/conversions");
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/campaigns/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        campaignService.delete(id);
        ra.addFlashAttribute("msg", "Campaign deleted");
        return "redirect:/campaigns";
    }

    /** Campaign performance report as CSV. */
    @GetMapping("/campaigns/export")
    public ResponseEntity<byte[]> export() {
        StringBuilder sb = new StringBuilder(
                "name,status,segment,sent,opened,clicked,bounced,open_rate,click_rate,bounce_rate,conversion_rate\n");
        campaignService.findAllDtos().forEach(d -> sb
                .append(EmailUtils.csv(d.getName())).append(',')
                .append(d.getStatus()).append(',')
                .append(EmailUtils.csv(d.getSegmentName())).append(',')
                .append(d.getSent()).append(',').append(d.getOpened()).append(',')
                .append(d.getClicked()).append(',').append(d.getBounced()).append(',')
                .append(String.format(java.util.Locale.US, "%.1f", d.getOpenRate())).append(',')
                .append(String.format(java.util.Locale.US, "%.1f", d.getClickRate())).append(',')
                .append(String.format(java.util.Locale.US, "%.1f", d.getBounceRate())).append(',')
                .append(String.format(java.util.Locale.US, "%.1f", d.getConversionRate())).append('\n'));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"campaign-report.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }
}
