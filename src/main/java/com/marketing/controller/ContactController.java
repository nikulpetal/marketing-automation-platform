package com.marketing.controller;

import com.marketing.model.Contact;
import com.marketing.service.ContactService;
import com.marketing.service.SegmentService;
import com.marketing.service.TrackingService;
import com.marketing.util.EmailUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
public class ContactController {

    private final ContactService contactService;
    private final SegmentService segmentService;
    private final TrackingService trackingService;

    public ContactController(ContactService contactService,
                             SegmentService segmentService,
                             TrackingService trackingService) {
        this.contactService = contactService;
        this.segmentService = segmentService;
        this.trackingService = trackingService;
    }

    @GetMapping("/contacts")
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String level,
                       Model model) {
        List<Contact> list = contactService.findAllByScore();
        if (q != null && !q.isBlank()) {
            String s = q.toLowerCase();
            list = list.stream().filter(c -> c.getFullName().toLowerCase().contains(s)
                    || c.getEmail().toLowerCase().contains(s)
                    || (c.getCompany() != null && c.getCompany().toLowerCase().contains(s))).toList();
        }
        if (level != null && !level.isBlank()) {
            list = list.stream().filter(c -> level.equals(c.getLevel())).toList();
        }
        model.addAttribute("contacts", list);
        model.addAttribute("q", q);
        model.addAttribute("level", level);
        return "contacts/list";
    }

    @PostMapping("/contacts/add")
    public String add(@RequestParam String email,
                      @RequestParam(required = false) String firstName,
                      @RequestParam(required = false) String lastName,
                      @RequestParam(required = false) String company,
                      @RequestParam(required = false) String phone,
                      RedirectAttributes ra) {
        Contact c = new Contact();
        c.setEmail(email);
        c.setFirstName(blankToNull(firstName));
        c.setLastName(blankToNull(lastName));
        c.setCompany(blankToNull(company));
        c.setPhone(blankToNull(phone));
        try {
            contactService.create(c);
            ra.addFlashAttribute("msg", "Contact added");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/contacts";
    }

    @GetMapping("/contacts/import")
    public String importPage() {
        return "contacts/import";
    }

    @PostMapping("/contacts/import")
    public String doImport(@RequestParam("file") MultipartFile file, RedirectAttributes ra) {
        if (file.isEmpty()) {
            ra.addFlashAttribute("error", "Please choose a CSV file");
            return "redirect:/contacts/import";
        }
        try {
            int[] r = contactService.importCsv(file);
            ra.addFlashAttribute("msg", "Imported " + r[0] + " contacts, skipped " + r[1]
                    + " (duplicates or invalid email)");
            return "redirect:/contacts";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Import failed: " + e.getMessage());
            return "redirect:/contacts/import";
        }
    }

    @GetMapping("/contacts/export")
    public ResponseEntity<byte[]> export() {
        StringBuilder sb = new StringBuilder("email,first_name,last_name,company,phone,lead_score,level,status\n");
        for (Contact c : contactService.findAllByScore()) {
            sb.append(EmailUtils.csv(c.getEmail())).append(',')
                    .append(EmailUtils.csv(c.getFirstName())).append(',')
                    .append(EmailUtils.csv(c.getLastName())).append(',')
                    .append(EmailUtils.csv(c.getCompany())).append(',')
                    .append(EmailUtils.csv(c.getPhone())).append(',')
                    .append(c.getLeadScore()).append(',')
                    .append(c.getLevel()).append(',')
                    .append(EmailUtils.csv(c.getStatus())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"contacts.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/contacts/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return contactService.find(id).map(c -> {
            model.addAttribute("contact", c);
            model.addAttribute("events", contactService.eventsOf(id));
            model.addAttribute("memberOf", segmentService.segmentsOf(id));
            model.addAttribute("allSegments", segmentService.findAll());
            return "contacts/detail";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Contact not found");
            return "redirect:/contacts";
        });
    }

    @PostMapping("/contacts/{id}/status")
    public String status(@PathVariable Long id, @RequestParam String status) {
        contactService.updateStatus(id, status);
        return "redirect:/contacts/" + id;
    }

    /** Records a behavioral event (page visit, form submit ...) and updates the lead score. */
    @PostMapping("/contacts/{id}/event")
    public String event(@PathVariable Long id, @RequestParam String eventType, RedirectAttributes ra) {
        contactService.find(id).ifPresent(c -> trackingService.record(c, eventType, null, null, "manual"));
        ra.addFlashAttribute("msg", "Event " + eventType + " recorded");
        return "redirect:/contacts/" + id;
    }

    @PostMapping("/contacts/{id}/segment")
    public String addToSegment(@PathVariable Long id, @RequestParam Long segmentId) {
        segmentService.addMember(segmentId, id);
        return "redirect:/contacts/" + id;
    }

    @PostMapping("/contacts/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        contactService.delete(id);
        ra.addFlashAttribute("msg", "Contact deleted");
        return "redirect:/contacts";
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
