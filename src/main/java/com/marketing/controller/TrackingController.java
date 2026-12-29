package com.marketing.controller;

import com.marketing.service.ContactService;
import com.marketing.service.TrackingService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Base64;

/**
 * Public tracking links used inside the emails (no login needed):
 * open pixel, click link, conversion link, unsubscribe link.
 */
@Controller
public class TrackingController {

    private static final byte[] PIXEL = Base64.getDecoder()
            .decode("R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7");

    private final ContactService contactService;
    private final TrackingService trackingService;

    public TrackingController(ContactService contactService, TrackingService trackingService) {
        this.contactService = contactService;
        this.trackingService = trackingService;
    }

    @GetMapping("/track/open/{campaignId}/{contactId}")
    public ResponseEntity<byte[]> open(@PathVariable Long campaignId,
                                       @PathVariable Long contactId,
                                       @RequestParam(defaultValue = "A") String v) {
        contactService.find(contactId)
                .ifPresent(c -> trackingService.record(c, "EMAIL_OPENED", campaignId, v, null));
        return ResponseEntity.ok().contentType(MediaType.IMAGE_GIF)
                .header("Cache-Control", "no-store").body(PIXEL);
    }

    @GetMapping("/track/click/{campaignId}/{contactId}")
    public String click(@PathVariable Long campaignId,
                        @PathVariable Long contactId,
                        @RequestParam(defaultValue = "A") String v) {
        contactService.find(contactId)
                .ifPresent(c -> trackingService.record(c, "EMAIL_CLICKED", campaignId, v, null));
        return "redirect:/thanks?c=" + campaignId + "&u=" + contactId + "&v=" + v;
    }

    @GetMapping("/track/convert/{campaignId}/{contactId}")
    public String convert(@PathVariable Long campaignId,
                          @PathVariable Long contactId,
                          @RequestParam(defaultValue = "A") String v) {
        contactService.find(contactId)
                .ifPresent(c -> trackingService.record(c, "FORM_SUBMIT", campaignId, v, null));
        return "redirect:/thanks?done=1";
    }

    @GetMapping("/thanks")
    public String thanks(@RequestParam(required = false) Long c,
                         @RequestParam(required = false) Long u,
                         @RequestParam(required = false) String v,
                         @RequestParam(required = false) String done,
                         Model model) {
        model.addAttribute("campaignId", c);
        model.addAttribute("contactId", u);
        model.addAttribute("variant", v == null ? "A" : v);
        model.addAttribute("done", done != null);
        return "thanks";
    }

    @GetMapping("/unsubscribe/{contactId}")
    public String unsubscribe(@PathVariable Long contactId, Model model) {
        contactService.find(contactId).ifPresent(contactService::unsubscribe);
        model.addAttribute("message", "You have been unsubscribed. You will not receive more emails.");
        model.addAttribute("done", true);
        return "thanks";
    }
}
