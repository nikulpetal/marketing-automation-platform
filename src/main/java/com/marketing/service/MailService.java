package com.marketing.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/** Sends HTML emails. In simulate mode nothing is sent, it just reports success. */
@Service
public class MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String from;

    @Value("${app.campaign.simulate:true}")
    private boolean simulate;

    public MailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean isSimulate() {
        return simulate;
    }

    /** Returns true if sent (or simulated), false if sending failed. */
    public boolean sendHtml(String to, String subject, String html) {
        if (simulate) {
            return true;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            return true;
        } catch (Exception e) {
            System.err.println("Email to " + to + " failed: " + e.getMessage());
            return false;
        }
    }
}
