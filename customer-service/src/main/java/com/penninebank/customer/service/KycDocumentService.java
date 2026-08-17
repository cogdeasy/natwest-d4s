package com.penninebank.customer.service;

import com.penninebank.common.audit.AuditLogger;
import com.penninebank.customer.domain.KycDocument;
import com.penninebank.customer.repository.KycDocumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.net.URI;
import java.util.List;

/**
 * Handles the KYC evidence lifecycle: direct customer uploads and pull-through
 * collection from the identity verification providers used by the onboarding
 * journeys.
 */
@Service
public class KycDocumentService {

    private static final Logger log = LoggerFactory.getLogger(KycDocumentService.class);

    private final KycDocumentRepository documentRepository;
    private final DocumentStorageService storageService;
    private final AuditLogger auditLogger;
    private final RestTemplate restTemplate = new RestTemplate();

    public KycDocumentService(KycDocumentRepository documentRepository,
                              DocumentStorageService storageService,
                              AuditLogger auditLogger) {
        this.documentRepository = documentRepository;
        this.storageService = storageService;
        this.auditLogger = auditLogger;
    }

    public KycDocument upload(Long customerId, String customerRef, String docType,
                              String fileName, String contentType, byte[] content,
                              String uploadedBy) throws IOException {
        String path = storageService.store(customerRef, fileName, content);

        KycDocument doc = new KycDocument();
        doc.setCustomerId(customerId);
        doc.setDocType(docType);
        doc.setFileName(fileName);
        doc.setStoragePath(path);
        doc.setContentType(contentType);
        doc.setSizeBytes((long) content.length);
        doc.setUploadedBy(uploadedBy);
        KycDocument saved = documentRepository.save(doc);

        auditLogger.record(uploadedBy, "KYC_DOCUMENT_UPLOADED", customerRef,
                "docType=" + docType + " fileName=" + fileName);
        return saved;
    }

    /**
     * Collect an evidence document that the identity verification provider has
     * made available at a callback location supplied with the verification
     * result. The onboarding journey passes the location straight through.
     */
    public KycDocument collectFromProvider(Long customerId, String customerRef, String docType,
                                           String sourceUrl, String requestedBy) throws IOException {
        log.info("Collecting provider evidence for {} from {}", customerRef, sourceUrl);
        byte[] content = restTemplate.getForObject(URI.create(sourceUrl), byte[].class);
        if (content == null) {
            throw new IOException("Provider returned no content for " + customerRef);
        }
        String fileName = sourceUrl.substring(sourceUrl.lastIndexOf('/') + 1);
        return upload(customerId, customerRef, docType, fileName,
                "application/octet-stream", content, requestedBy);
    }

    public KycDocument get(Long documentId) {
        return documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("No such document: " + documentId));
    }

    public List<KycDocument> listForCustomer(Long customerId) {
        return documentRepository.findByCustomerId(customerId);
    }

    public byte[] content(KycDocument document) throws IOException {
        return storageService.read(document.getStoragePath());
    }
}
