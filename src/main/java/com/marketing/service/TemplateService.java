package com.marketing.service;

import com.marketing.model.EmailTemplate;
import com.marketing.repository.TemplateRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TemplateService {

    private final TemplateRepository templateRepository;

    public TemplateService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public List<EmailTemplate> findAll() {
        return templateRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<EmailTemplate> find(Long id) {
        return templateRepository.findById(id);
    }

    public EmailTemplate save(EmailTemplate t) {
        if (t.getCreatedAt() == null) {
            t.setCreatedAt(LocalDateTime.now());
        }
        return templateRepository.save(t);
    }

    public void delete(Long id) {
        templateRepository.deleteById(id);
    }
}
