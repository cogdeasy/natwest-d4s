package com.penninebank.reconciliation.service;

import com.penninebank.common.crypto.LegacyDigest;
import com.penninebank.reconciliation.domain.ReconciliationBreak;
import com.penninebank.reconciliation.domain.SettlementRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Compares the platform's payment instructions against the scheme settlement
 * extract for a value date and records any breaks.
 */
@Service
public class ReconciliationService {

    private static final Logger log = LoggerFactory.getLogger(ReconciliationService.class);

    private final JdbcTemplate jdbcTemplate;

    public ReconciliationService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<ReconciliationBreak> reconcile(LocalDate valueDate, List<SettlementRecord> records) {
        Map<String, BigDecimal> platformAmounts = platformAmounts(valueDate);
        Map<String, BigDecimal> schemeAmounts = new HashMap<>();
        List<ReconciliationBreak> breaks = new ArrayList<>();

        for (SettlementRecord record : records) {
            schemeAmounts.put(record.getPaymentRef(), record.getClearedAmount());
            BigDecimal platformAmount = platformAmounts.get(record.getPaymentRef());
            if (platformAmount == null) {
                breaks.add(new ReconciliationBreak(record.getPaymentRef(),
                        ReconciliationBreak.Kind.MISSING_ON_PLATFORM, null,
                        record.getClearedAmount()));
            } else if (platformAmount.compareTo(record.getClearedAmount()) != 0) {
                breaks.add(new ReconciliationBreak(record.getPaymentRef(),
                        ReconciliationBreak.Kind.AMOUNT_MISMATCH, platformAmount,
                        record.getClearedAmount()));
            }
        }

        platformAmounts.forEach((paymentRef, amount) -> {
            if (!schemeAmounts.containsKey(paymentRef)) {
                breaks.add(new ReconciliationBreak(paymentRef,
                        ReconciliationBreak.Kind.MISSING_AT_SCHEME, amount, null));
            }
        });

        persist(valueDate, breaks);
        return breaks;
    }

    private Map<String, BigDecimal> platformAmounts(LocalDate valueDate) {
        Map<String, BigDecimal> amounts = new HashMap<>();
        jdbcTemplate.query(
                "SELECT payment_ref, amount FROM settlement_position WHERE value_date = ?",
                rs -> {
                    amounts.put(rs.getString("payment_ref"), rs.getBigDecimal("amount"));
                },
                valueDate);
        return amounts;
    }

    private void persist(LocalDate valueDate, List<ReconciliationBreak> breaks) {
        for (ReconciliationBreak item : breaks) {
            jdbcTemplate.update(
                    "INSERT INTO reconciliation_break (value_date, payment_ref, break_kind, "
                            + "platform_amount, scheme_amount) VALUES (?, ?, ?, ?, ?)",
                    valueDate, item.getPaymentRef(), item.getKind().name(),
                    item.getPlatformAmount(), item.getSchemeAmount());
        }
        log.info("Recorded {} reconciliation breaks for value date {}", breaks.size(), valueDate);
    }

    /**
     * Records the fingerprint of a processed extract so that a redelivery of the
     * same file can be detected by the control report.
     */
    public String recordFileFingerprint(String fileName, String content) {
        String fingerprint = LegacyDigest.fileFingerprint(content.getBytes(StandardCharsets.UTF_8));
        jdbcTemplate.update(
                "INSERT INTO settlement_file_log (file_name, fingerprint, processed_at) "
                        + "VALUES (?, ?, CURRENT_TIMESTAMP)",
                fileName, fingerprint);
        return fingerprint;
    }
}
