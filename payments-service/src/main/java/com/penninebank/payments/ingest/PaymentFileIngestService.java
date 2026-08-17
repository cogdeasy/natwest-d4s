package com.penninebank.payments.ingest;

import com.penninebank.common.audit.AuditLogger;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentFileIngestService {

    private final PaymentFileParser parser = new PaymentFileParser();
    private final AuditLogger auditLogger;

    public PaymentFileIngestService(AuditLogger auditLogger) {
        this.auditLogger = auditLogger;
    }

    public List<CreditTransfer> ingest(String submittedBy, byte[] fileContent) {
        List<CreditTransfer> transfers = parser.parse(fileContent);
        auditLogger.record(submittedBy, "BULK_FILE_INGESTED", submittedBy,
                "transfers=" + transfers.size());
        return transfers;
    }
}
