package com.marketing.controller;

import com.marketing.model.EmailTemplate;
import com.marketing.service.TemplateService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TemplateController {

    private final TemplateService templateService;

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping("/templates")
    public String list(Model model) {
        model.addAttribute("templates", templateService.findAll());
        return "templates/list";
    }

    @GetMapping("/templates/new")
    public String create(Model model) {
        EmailTemplate t = new EmailTemplate();
        t.setBody("<h2>Hi {{firstName}},</h2>\n<p>Write your message here.</p>");
        model.addAttribute("template", t);
        return "templates/builder";
    }

    @GetMapping("/templates/{id}/edit")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return templateService.find(id).map(t -> {
            model.addAttribute("template", t);
            return "templates/builder";
        }).orElseGet(() -> {
            ra.addFlashAttribute("error", "Template not found");
            return "redirect:/templates";
        });
    }

    @PostMapping("/templates/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam String name,
                       @RequestParam String subject,
                       @RequestParam(required = false) String category,
                       @RequestParam String body,
                       RedirectAttributes ra) {
        EmailTemplate t = id == null ? new EmailTemplate() : templateService.find(id).orElse(new EmailTemplate());
        t.setName(name);
        t.setSubject(subject);
        t.setCategory(category);
        t.setBody(body);
        templateService.save(t);
        ra.addFlashAttribute("msg", "Template saved");
        return "redirect:/templates";
    }

    @PostMapping("/templates/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        templateService.delete(id);
        ra.addFlashAttribute("msg", "Template deleted");
        return "redirect:/templates";
    }
}
