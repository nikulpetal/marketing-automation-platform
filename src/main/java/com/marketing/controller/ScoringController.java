package com.marketing.controller;

import com.marketing.model.Contact;
import com.marketing.repository.ContactRepository;
import com.marketing.service.ScoringService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ScoringController {

    private final ScoringService scoringService;
    private final ContactRepository contactRepository;

    public ScoringController(ScoringService scoringService, ContactRepository contactRepository) {
        this.scoringService = scoringService;
        this.contactRepository = contactRepository;
    }

    /** Lead scoring overview: distribution, top leads and the rules in use. */
    @GetMapping("/scoring")
    public String overview(Model model) {
        List<Contact> all = contactRepository.findAllByOrderByLeadScoreDesc();
        int hot = scoringService.getHot();
        int warm = scoringService.getWarm();
        model.addAttribute("topLeads", all.stream().limit(15).toList());
        model.addAttribute("hotLeads", contactRepository.countByLeadScoreGreaterThanEqual(hot));
        model.addAttribute("warmLeads", contactRepository.countByLeadScoreBetween(warm, hot - 1));
        model.addAttribute("coldLeads", contactRepository.countByLeadScoreLessThan(warm));
        model.addAttribute("hot", hot);
        model.addAttribute("warm", warm);
        model.addAttribute("decayDays", scoringService.getDecayDays());
        model.addAttribute("rules", scoringService.findRules());
        return "scoring/index";
    }

    @GetMapping("/admin/scoring-rules")
    public String rules(Model model) {
        model.addAttribute("rules", scoringService.findRules());
        return "admin/scoring-rules";
    }

    @PostMapping("/admin/scoring-rules/add")
    public String add(@RequestParam String condition,
                      @RequestParam int scoreValue,
                      @RequestParam(defaultValue = "1.0") double weight,
                      RedirectAttributes ra) {
        scoringService.addRule(condition, scoreValue, weight);
        ra.addFlashAttribute("msg", "Rule added");
        return "redirect:/admin/scoring-rules";
    }

    @PostMapping("/admin/scoring-rules/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        scoringService.deleteRule(id);
        ra.addFlashAttribute("msg", "Rule deleted");
        return "redirect:/admin/scoring-rules";
    }
}
