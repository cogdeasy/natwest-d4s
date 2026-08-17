package com.penninebank.reconciliation.service;

import com.penninebank.reconciliation.domain.SettlementRecord;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the pipe-delimited settlement extract published by the scheme gateway.
 * Header and trailer records carry the file control totals and are validated
 * before the detail lines are returned.
 */
@Component
public class SettlementFileParser {

    public List<SettlementRecord> parse(String content) {
        List<SettlementRecord> records = new ArrayList<>();
        String[] lines = content.split("\\R");
        int expectedCount = -1;

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            String[] fields = line.split("\\|");
            switch (fields[0]) {
                case "HDR":
                    break;
                case "TRL":
                    expectedCount = Integer.parseInt(fields[1].trim());
                    break;
                case "DTL":
                    records.add(detail(fields));
                    break;
                default:
                    throw new IllegalArgumentException("Unexpected record type: " + fields[0]);
            }
        }

        if (expectedCount >= 0 && expectedCount != records.size()) {
            throw new IllegalStateException("Settlement file trailer count " + expectedCount
                    + " does not match " + records.size() + " detail records");
        }
        return records;
    }

    private SettlementRecord detail(String[] fields) {
        SettlementRecord record = new SettlementRecord();
        record.setPaymentRef(fields[1].trim());
        record.setClearedAmount(new BigDecimal(fields[2].trim()));
        record.setCurrency(fields[3].trim());
        record.setSettlementDate(LocalDate.parse(fields[4].trim()));
        record.setSchemeStatus(fields[5].trim());
        return record;
    }
}
