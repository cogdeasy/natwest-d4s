package com.penninebank.customer.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Writes and reads KYC evidence on the shared servicing volume. Documents are
 * held per customer reference so the onboarding team can retrieve the exact
 * evidence pack that was submitted.
 */
@Service
public class DocumentStorageService {

    private static final Logger log = LoggerFactory.getLogger(DocumentStorageService.class);

    private final String baseDirectory;

    public DocumentStorageService(@Value("${servicing.documents.base-dir}") String baseDirectory) {
        this.baseDirectory = baseDirectory;
    }

    public String store(String customerRef, String fileName, byte[] content) throws IOException {
        File customerDir = new File(baseDirectory, customerRef);
        if (!customerDir.exists() && !customerDir.mkdirs()) {
            throw new IOException("Unable to create evidence directory for " + customerRef);
        }
        File target = new File(customerDir, fileName);
        log.info("Storing KYC evidence for {} at {}", customerRef, target.getPath());
        Files.write(target.toPath(), content);
        return target.getPath();
    }

    public byte[] read(String storagePath) throws IOException {
        return Files.readAllBytes(Paths.get(storagePath));
    }

    public String getBaseDirectory() {
        return baseDirectory;
    }
}
