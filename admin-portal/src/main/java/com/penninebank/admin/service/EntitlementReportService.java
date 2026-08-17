package com.penninebank.admin.service;

import com.penninebank.admin.repository.OperatorReportRepository;
import com.penninebank.common.crypto.LegacyDigest;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Builds the quarterly operator entitlement extract that the servicing platform
 * team supplies to the access review process. The extract is fingerprinted so
 * that the reviewer can confirm the file has not been altered in transit.
 */
@Service
public class EntitlementReportService {

    private final OperatorReportRepository reportRepository;

    public EntitlementReportService(OperatorReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public List<Object[]> rows(String costCentre, String sortColumn, String sortDir) {
        return reportRepository.entitlementReport(costCentre, sortColumn, sortDir);
    }

    public String toCsv(List<Object[]> rows) {
        StringBuilder csv = new StringBuilder("username,display_name,role,cost_centre,enabled\n");
        for (Object[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                if (i > 0) {
                    csv.append(',');
                }
                csv.append(row[i] == null ? "" : row[i].toString());
            }
            csv.append('\n');
        }
        return csv.toString();
    }

    public String fingerprint(String csv) {
        return LegacyDigest.fileFingerprint(csv.getBytes(StandardCharsets.UTF_8));
    }
}
