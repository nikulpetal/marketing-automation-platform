package com.marketing.controller;

import com.marketing.model.Workflow;
import com.marketing.service.SegmentService;
import com.marketing.service.TemplateService;
import com.marketing.service.WorkflowService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class WorkflowController {

    private final WorkflowService workflowService;
    private final SegmentService segmentService;
    private final TemplateService templateService;

    public WorkflowController(WorkflowService workflowService,
                              SegmentService segmentService,
                              TemplateService templateService) {
        this.workflowService = workflowService;
        this.segmentService = segmentService;
        this.templateService = templateService;
    }

    @GetMapping("/workflows")
    public String list(Model model) {
        model.addAttribute("workflows", workflowService.findAll());
        model.addAttribute("segments", segmentService.findAll());
        model.addAttribute("templates", templateService.findAll());
        return "workflows/list";
    }

    @PostMapping("/workflows/save")
    public String save(@RequestParam String name,
                       @RequestParam String triggerEvent,
                       @RequestParam String action,
                       @RequestParam(required = false) String points,
                       @RequestParam(required = false) Long segmentId,
                       @RequestParam(required = false) Long templateId,
                       @RequestParam(required = false) String status,
                       RedirectAttributes ra) {
        String value;
        switch (action) {
            case "ADD_SCORE":
                value = points == null || points.isBlank() ? "5" : points.trim();
                break;
            case "ADD_TO_SEGMENT":
                value = segmentId == null ? "" : String.valueOf(segmentId);
                break;
            case "SEND_EMAIL":
                value = templateId == null ? "" : String.valueOf(templateId);
                break;
            default:
                value = status == null ? "ENGAGED" : status;
                break;
        }
        if (value.isEmpty()) {
            ra.addFlashAttribute("error", "Please choose a value for the action");
            return "redirect:/workflows";
        }
        Workflow w = new Workflow();
        w.setName(name);
        w.setTriggerEvent(triggerEvent);
        w.setAction(action);
        w.setActionValue(value);
        w.setActive(true);
        workflowService.save(w);
        ra.addFlashAttribute("msg", "Workflow created");
        return "redirect:/workflows";
    }

    @PostMapping("/workflows/{id}/toggle")
    public String toggle(@PathVariable Long id) {
        workflowService.toggle(id);
        return "redirect:/workflows";
    }

    @PostMapping("/workflows/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        workflowService.delete(id);
        ra.addFlashAttribute("msg", "Workflow deleted");
        return "redirect:/workflows";
    }
}
