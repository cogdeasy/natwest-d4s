package com.penninebank.admin.web;

import com.penninebank.admin.service.OperatorAccountService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Landing page for the servicing portal.
 */
@Controller
public class DashboardController {

    private final OperatorAccountService operatorAccountService;

    public DashboardController(OperatorAccountService operatorAccountService) {
        this.operatorAccountService = operatorAccountService;
    }

    @GetMapping({"/", "/portal"})
    public String dashboard(Authentication authentication,
                            @RequestParam(required = false) String searchTerm,
                            Model model) {
        model.addAttribute("operator", authentication == null ? "unknown" : authentication.getName());
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("operatorCount", operatorAccountService.all().size());
        return "admin/dashboard";
    }
}
