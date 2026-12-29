package com.marketing.controller;

import com.marketing.model.Contact;
import com.marketing.model.Segment;
import com.marketing.service.ContactService;
import com.marketing.service.SegmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class SegmentController {

    private final SegmentService segmentService;
    private final ContactService contactService;

    public SegmentController(SegmentService segmentService, ContactService contactService) {
        this.segmentService = segmentService;
        this.contactService = contactService;
    }

    @GetMapping("/segments")
    public String list(Model model) {
        model.addAttribute("segments", segmentService.findAllDtos());
        return "segments/list";
    }

    @GetMapping("/segments/new")
    public String createPage() {
        return "segments/create";
    }

    @PostMapping("/segments/save")
    public String save(@RequestParam String name,
                       @RequestParam(required = false) String description,
                       @RequestParam String criteriaType,
                       @RequestParam(required = false) String criteriaValue,
                       RedirectAttributes ra) {
        Segment s = new Segment();
        s.setName(name);
        s.setDescription(description);
        boolean noValue = criteriaType.equals("MANUAL") || criteriaType.equals("ALL")
                || criteriaType.equals("HAS_COMPANY");
        s.setCriteria(noValue ? criteriaType : criteriaType + ":" + (criteriaValue == null ? "" : criteriaValue.trim()));
        Segment saved = segmentService.save(s);
        int n = segmentService.refresh(saved);
        ra.addFlashAttribute("msg", "Segment created with " + n + " contacts");
        return "redirect:/segments";
    }

    @GetMapping("/segments/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return segmentService.find(id).map(s -> {
            List<Contact> members = segmentService.members(id);
            model.addAttribute("segment", s);
            model.addAttribute("members", members);
            model.addAttribute("allContacts", contactService.findAllByScore());
            return "segments/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Segment not found");
            return "redirect:/segments";
        });
    }

    @PostMapping("/segments/{id}/refresh")
    public String refresh(@PathVariable Long id, RedirectAttributes ra) {
        segmentService.find(id).ifPresent(s -> {
            int n = segmentService.refresh(s);
            ra.addFlashAttribute("msg", "Segment refreshed: " + n + " contacts");
        });
        return "redirect:/segments/" + id;
    }

    @PostMapping("/segments/{id}/add")
    public String add(@PathVariable Long id, @RequestParam Long contactId) {
        segmentService.addMember(id, contactId);
        return "redirect:/segments/" + id;
    }

    @PostMapping("/segments/{id}/remove/{contactId}")
    public String remove(@PathVariable Long id, @PathVariable Long contactId) {
        segmentService.removeMember(id, contactId);
        return "redirect:/segments/" + id;
    }

    @PostMapping("/segments/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        segmentService.delete(id);
        ra.addFlashAttribute("msg", "Segment deleted");
        return "redirect:/segments";
    }
}
