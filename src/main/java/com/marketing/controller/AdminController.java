package com.marketing.controller;

import com.marketing.repository.CampaignRepository;
import com.marketing.repository.ContactRepository;
import com.marketing.repository.ScoringRepository;
import com.marketing.repository.TrackingEventRepository;
import com.marketing.repository.WorkflowRepository;
import com.marketing.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Admin only pages (see SecurityConfig: /admin/** needs ROLE_ADMIN). */
@Controller
public class AdminController {

    private final UserService userService;
    private final ContactRepository contactRepository;
    private final CampaignRepository campaignRepository;
    private final WorkflowRepository workflowRepository;
    private final ScoringRepository scoringRepository;
    private final TrackingEventRepository eventRepository;

    public AdminController(UserService userService,
                           ContactRepository contactRepository,
                           CampaignRepository campaignRepository,
                           WorkflowRepository workflowRepository,
                           ScoringRepository scoringRepository,
                           TrackingEventRepository eventRepository) {
        this.userService = userService;
        this.contactRepository = contactRepository;
        this.campaignRepository = campaignRepository;
        this.workflowRepository = workflowRepository;
        this.scoringRepository = scoringRepository;
        this.eventRepository = eventRepository;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("userCount", userService.findAll().size());
        model.addAttribute("contactCount", contactRepository.count());
        model.addAttribute("campaignCount", campaignRepository.count());
        model.addAttribute("workflowCount", workflowRepository.count());
        model.addAttribute("ruleCount", scoringRepository.count());
        model.addAttribute("eventCount", eventRepository.count());
        model.addAttribute("recentEvents", eventRepository.findTop20ByOrderByEventTimeDesc());
        return "admin/dashboard";
    }

    @GetMapping("/admin/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String role(@PathVariable Long id, @RequestParam String role, RedirectAttributes ra) {
        userService.updateRole(id, role);
        ra.addFlashAttribute("msg", "Role updated");
        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/delete")
    public String delete(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        boolean self = userService.findAll().stream()
                .anyMatch(u -> u.getId().equals(id) && u.getEmail().equals(auth.getName()));
        if (self) {
            ra.addFlashAttribute("error", "You cannot delete your own account");
        } else {
            userService.delete(id);
            ra.addFlashAttribute("msg", "User deleted");
        }
        return "redirect:/admin/users";
    }
}
