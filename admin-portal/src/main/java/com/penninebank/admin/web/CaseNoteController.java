package com.penninebank.admin.web;

import com.penninebank.admin.service.CaseNoteService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Servicing case notes for a customer. Agents capture the outcome of each
 * interaction here; the notes are rendered back into the customer timeline.
 */
@Controller
public class CaseNoteController {

    private final CaseNoteService caseNoteService;

    public CaseNoteController(CaseNoteService caseNoteService) {
        this.caseNoteService = caseNoteService;
    }

    @GetMapping("/portal/customers/{customerRef}/notes")
    public String timeline(@PathVariable String customerRef, Model model) {
        model.addAttribute("customerRef", customerRef);
        model.addAttribute("notes", caseNoteService.forCustomer(customerRef));
        return "admin/case-notes";
    }

    @PostMapping("/portal/customers/{customerRef}/notes")
    public String add(@PathVariable String customerRef,
                      @RequestParam String category,
                      @RequestParam String body,
                      Authentication authentication) {
        caseNoteService.add(customerRef, category, body, authentication.getName());
        return "redirect:/portal/customers/" + customerRef + "/notes";
    }
}
