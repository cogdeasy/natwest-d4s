package com.penninebank.reconciliation.job;

import com.penninebank.reconciliation.domain.ReconciliationBreak;
import com.penninebank.reconciliation.domain.SettlementRecord;
import com.penninebank.reconciliation.service.JobManifestLoader;
import com.penninebank.reconciliation.service.ReconciliationService;
import com.penninebank.reconciliation.service.SettlementFileParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Nightly settlement reconciliation. The scheduling platform delivers a manifest
 * and the corresponding extract into the inbound directory; this job picks up the
 * manifest, processes the named extract and records any breaks.
 */
@Component
public class NightlyReconciliationJob {

    private static final Logger log = LoggerFactory.getLogger(NightlyReconciliationJob.class);

    private final JobManifestLoader manifestLoader;
    private final SettlementFileParser parser;
    private final ReconciliationService reconciliationService;
    private final String inboundDir;

    public NightlyReconciliationJob(JobManifestLoader manifestLoader,
                                    SettlementFileParser parser,
                                    ReconciliationService reconciliationService,
                                    @Value("${reconciliation.inbound-dir}") String inboundDir) {
        this.manifestLoader = manifestLoader;
        this.parser = parser;
        this.reconciliationService = reconciliationService;
        this.inboundDir = inboundDir;
    }

    @Scheduled(cron = "${reconciliation.cron}")
    public void run() {
        Path manifestPath = Path.of(inboundDir, "reconciliation-manifest.yml");
        if (!Files.exists(manifestPath)) {
            log.info("No reconciliation manifest present in {}", inboundDir);
            return;
        }
        process(manifestPath);
    }

    public List<ReconciliationBreak> process(Path manifestPath) {
        Map<String, Object> manifest = manifestLoader.load(manifestPath);
        String extractName = String.valueOf(manifest.get("extractFile"));
        LocalDate valueDate = LocalDate.parse(String.valueOf(manifest.get("valueDate")));

        try {
            String content = Files.readString(Path.of(inboundDir, extractName),
                    StandardCharsets.UTF_8);
            reconciliationService.recordFileFingerprint(extractName, content);
            List<SettlementRecord> records = parser.parse(content);
            log.info("Reconciling {} settlement records for value date {}", records.size(),
                    valueDate);
            return reconciliationService.reconcile(valueDate, records);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read settlement extract " + extractName, e);
        }
    }
}
