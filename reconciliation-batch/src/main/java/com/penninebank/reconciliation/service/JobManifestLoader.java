package com.penninebank.reconciliation.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Loads the per-run job manifest that the scheduling platform drops alongside
 * the settlement extract. The manifest names the file to process, the value date
 * and the downstream ledger the results are posted to.
 */
@Component
public class JobManifestLoader {

    private static final Logger log = LoggerFactory.getLogger(JobManifestLoader.class);

    private final Yaml yaml = new Yaml();

    @SuppressWarnings("unchecked")
    public Map<String, Object> load(Path manifestPath) {
        try {
            String content = Files.readString(manifestPath, StandardCharsets.UTF_8);
            Map<String, Object> manifest = yaml.load(content);
            log.info("Loaded reconciliation manifest {} for value date {}",
                    manifestPath.getFileName(), manifest.get("valueDate"));
            return manifest;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read job manifest " + manifestPath, e);
        }
    }
}
