package com.penninebank.payments.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Produces the operations report exports. A report is written to the export
 * staging area as CSV and then compressed for delivery to the downstream
 * regulatory reporting share.
 */
@Service
public class ReportArchiveService {

    private static final Logger log = LoggerFactory.getLogger(ReportArchiveService.class);

    private final String exportDir;

    public ReportArchiveService(@Value("${payments.reports.export-dir:/var/servicing/exports}") String exportDir) {
        this.exportDir = exportDir;
    }

    public String exportAndArchive(String reportName, List<Map<String, Object>> rows) throws Exception {
        Path dir = Paths.get(exportDir);
        Files.createDirectories(dir);
        Path csv = dir.resolve(reportName + ".csv");
        String content = rows.stream()
                .map(r -> r.values().stream().map(String::valueOf).collect(Collectors.joining(",")))
                .collect(Collectors.joining("\n"));
        Files.write(csv, content.getBytes(StandardCharsets.UTF_8));

        String command = "cd " + exportDir + " && zip -q -r " + reportName + ".zip " + reportName + ".csv";
        log.info("Archiving report export: {}", command);
        Process process = Runtime.getRuntime().exec(new String[]{"/bin/sh", "-c", command});
        int exit = process.waitFor();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                log.warn("archive: {}", line);
            }
        }
        if (exit != 0) {
            throw new IllegalStateException("Archive step failed with exit code " + exit);
        }
        return dir.resolve(reportName + ".zip").toString();
    }
}
