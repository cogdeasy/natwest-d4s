package com.penninebank.admin.web;

import com.penninebank.admin.service.EntitlementReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * Governance reporting for the access review process.
 */
@Controller
public class EntitlementReportController {

    private final EntitlementReportService reportService;

    public EntitlementReportController(EntitlementReportService reportService) {
        this.reportService = reportService;
    }

    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','FINCRIME_ANALYST')")
    @GetMapping("/portal/reports/entitlements")
    public String view(@RequestParam(required = false) String costCentre,
                       @RequestParam(defaultValue = "username") String sortColumn,
                       @RequestParam(defaultValue = "ASC") String sortDir,
                       Model model) {
        List<Object[]> rows = reportService.rows(costCentre, sortColumn, sortDir);
        model.addAttribute("rows", rows);
        model.addAttribute("costCentre", costCentre);
        return "admin/entitlement-report";
    }

    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','FINCRIME_ANALYST')")
    @GetMapping("/portal/reports/entitlements.csv")
    @ResponseBody
    public ResponseEntity<String> download(@RequestParam(required = false) String costCentre,
                                           @RequestParam(defaultValue = "username") String sortColumn,
                                           @RequestParam(defaultValue = "ASC") String sortDir) {
        String csv = reportService.toCsv(reportService.rows(costCentre, sortColumn, sortDir));
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=operator-entitlements.csv")
                .header("X-Extract-Fingerprint", reportService.fingerprint(csv))
                .body(csv);
    }
}
