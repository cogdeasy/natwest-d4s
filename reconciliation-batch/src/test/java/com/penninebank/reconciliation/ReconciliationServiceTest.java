package com.penninebank.reconciliation;

import com.penninebank.reconciliation.domain.ReconciliationBreak;
import com.penninebank.reconciliation.domain.SettlementRecord;
import com.penninebank.reconciliation.service.ReconciliationService;
import com.penninebank.reconciliation.service.SettlementFileParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ReconciliationServiceTest {

    private static final LocalDate VALUE_DATE = LocalDate.of(2024, 6, 14);

    private static final String EXTRACT = String.join("\n",
            "HDR|FPS|2024-06-14",
            "DTL|PMT-000000000001|125.00|GBP|2024-06-14|SETTLED",
            "DTL|PMT-000000000002|80.00|GBP|2024-06-14|SETTLED",
            "DTL|PMT-000000000004|42.00|GBP|2024-06-14|SETTLED",
            "TRL|3");

    @Autowired
    private SettlementFileParser parser;

    @Autowired
    private ReconciliationService reconciliationService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void seedPositions() {
        jdbcTemplate.update("DELETE FROM reconciliation_break");
        jdbcTemplate.update("DELETE FROM settlement_position");
        insert("PMT-000000000001", "125.00");
        insert("PMT-000000000002", "95.00");
        insert("PMT-000000000003", "10.00");
    }

    @Test
    void parsesExtractAndValidatesTrailerCount() {
        List<SettlementRecord> records = parser.parse(EXTRACT);
        assertEquals(3, records.size());
        assertEquals("PMT-000000000001", records.get(0).getPaymentRef());
    }

    @Test
    void reportsAmountMismatchesAndBothSidedMissingItems() {
        List<ReconciliationBreak> breaks =
                reconciliationService.reconcile(VALUE_DATE, parser.parse(EXTRACT));

        assertEquals(3, breaks.size());
        assertTrue(breaks.stream().anyMatch(b -> b.getPaymentRef().equals("PMT-000000000002")
                && b.getKind() == ReconciliationBreak.Kind.AMOUNT_MISMATCH));
        assertTrue(breaks.stream().anyMatch(b -> b.getPaymentRef().equals("PMT-000000000003")
                && b.getKind() == ReconciliationBreak.Kind.MISSING_AT_SCHEME));
        assertTrue(breaks.stream().anyMatch(b -> b.getPaymentRef().equals("PMT-000000000004")
                && b.getKind() == ReconciliationBreak.Kind.MISSING_ON_PLATFORM));

        Integer persisted = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM reconciliation_break WHERE value_date = ?", Integer.class,
                VALUE_DATE);
        assertEquals(3, persisted);
    }

    private void insert(String paymentRef, String amount) {
        jdbcTemplate.update("INSERT INTO settlement_position (value_date, payment_ref, amount, "
                + "currency) VALUES (?, ?, ?, 'GBP')", VALUE_DATE, paymentRef, amount);
    }
}
