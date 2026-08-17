package com.penninebank.admin.web;

import com.penninebank.admin.domain.OperatorAccount;
import com.penninebank.admin.domain.OperatorRole;
import com.penninebank.admin.service.OperatorAccountService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Operator administration screens. Provisioning and de-provisioning are
 * restricted to the platform administration team; the screens are linked from
 * the governance section of the portal.
 */
@Controller
public class OperatorAdminController {

    private final OperatorAccountService operatorAccountService;

    public OperatorAdminController(OperatorAccountService operatorAccountService) {
        this.operatorAccountService = operatorAccountService;
    }

    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @GetMapping("/portal/operators")
    public String list(Model model) {
        model.addAttribute("operators", operatorAccountService.all());
        model.addAttribute("roles", OperatorRole.values());
        return "admin/operators";
    }

    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @PostMapping("/portal/operators")
    public String provision(@RequestParam String username,
                            @RequestParam String displayName,
                            @RequestParam String costCentre,
                            @RequestParam OperatorRole role,
                            @RequestParam String initialPassword) {
        operatorAccountService.provision(username, displayName, costCentre, role, initialPassword);
        return "redirect:/portal/operators";
    }

    @PostMapping("/portal/operators/{operatorId}/role")
    public String changeRole(@PathVariable Long operatorId, @RequestParam OperatorRole role) {
        OperatorAccount updated = operatorAccountService.changeRole(operatorId, role);
        return "redirect:/portal/operators?updated=" + updated.getUsername();
    }

    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    @PostMapping("/portal/operators/{operatorId}/enabled")
    public String setEnabled(@PathVariable Long operatorId, @RequestParam boolean enabled) {
        operatorAccountService.setEnabled(operatorId, enabled);
        return "redirect:/portal/operators";
    }
}
