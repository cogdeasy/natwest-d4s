package com.penninebank.payments.controller;

import com.penninebank.payments.repository.TransactionSearchRepository;
import com.penninebank.payments.service.ReportArchiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Operations reporting endpoints used by the servicing console and the daily
 * regulatory reporting job.
 */
@RestController
@RequestMapping("/api/v1/operations/reports")
@Tag(name = "Operations Reporting", description = "Back-office payment reporting")
public class OperationsReportController {

    private final TransactionSearchRepository searchRepository;
    private final ReportArchiveService archiveService;

    public OperationsReportController(TransactionSearchRepository searchRepository,
                                      ReportArchiveService archiveService) {
        this.searchRepository = searchRepository;
        this.archiveService = archiveService;
    }

    @GetMapping("/transactions")
    @Operation(summary = "Search payment instructions across the book")
    @PreAuthorize("hasRole('OPERATIONS')")
    public List<Map<String, Object>> transactions(
            @RequestParam(required = false) String customerRef,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String fromDate,
            @RequestParam(required = false) String toDate,
            @RequestParam(defaultValue = "submitted_at") String sortColumn,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return searchRepository.search(customerRef, status, fromDate, toDate, sortColumn, sortDir);
    }

    @GetMapping("/daily-totals")
    @Operation(summary = "Daily payment totals by status")
    @PreAuthorize("hasRole('OPERATIONS')")
    public List<Map<String, Object>> dailyTotals(@RequestParam String reportDate,
                                                 @RequestParam(defaultValue = "FPS") String scheme) {
        return searchRepository.dailyTotals(reportDate, scheme);
    }

    @PostMapping("/export")
    @Operation(summary = "Export and archive a payment report for downstream reporting")
    public Map<String, String> export(@RequestParam String reportName,
                                      @RequestParam(required = false) String status) throws Exception {
        List<Map<String, Object>> rows =
                searchRepository.search(null, status, null, null, "submitted_at", "DESC");
        String archive = archiveService.exportAndArchive(reportName, rows);
        return Map.of("archive", archive, "rows", String.valueOf(rows.size()));
    }
}
