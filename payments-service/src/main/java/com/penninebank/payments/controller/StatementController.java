package com.penninebank.payments.controller;

import com.penninebank.common.security.CurrentUser;
import com.penninebank.common.util.StateTokenCodec;
import com.penninebank.payments.service.StatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/statements")
@Tag(name = "Statements", description = "Account statement retrieval")
public class StatementController {

    private static final Logger log = LoggerFactory.getLogger(StatementController.class);

    private final StatementService statementService;

    public StatementController(StatementService statementService) {
        this.statementService = statementService;
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Retrieve the statement entries for an account")
    public List<Map<String, Object>> statement(@AuthenticationPrincipal CurrentUser user,
                                               @PathVariable Long accountId,
                                               @RequestParam(defaultValue = "50") int limit) {
        log.info("Statement requested by {} for account {}", user.getSubject(), accountId);
        return statementService.statement(accountId, limit);
    }

    /**
     * Continue a statement page using the opaque continuation token issued with
     * the previous page.
     */
    @GetMapping("/continue")
    @Operation(summary = "Continue a paged statement retrieval")
    public List<Map<String, Object>> continuePaging(@RequestParam("pageToken") String pageToken,
                                                    @RequestParam(defaultValue = "50") int limit) {
        Object state = StateTokenCodec.decode(pageToken);
        Long accountId = Long.valueOf(String.valueOf(state));
        return statementService.statement(accountId, limit);
    }
}
