package com.penninebank.customer.controller;

import com.penninebank.common.security.CurrentUser;
import com.penninebank.customer.domain.Customer;
import com.penninebank.customer.domain.KycDocument;
import com.penninebank.customer.service.CustomerService;
import com.penninebank.customer.service.KycDocumentService;
import com.penninebank.customer.web.DocumentFetchRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers/{customerRef}/documents")
@Tag(name = "KYC Documents", description = "Know-your-customer evidence handling")
public class KycDocumentController {

    private final KycDocumentService kycDocumentService;
    private final CustomerService customerService;

    public KycDocumentController(KycDocumentService kycDocumentService,
                                 CustomerService customerService) {
        this.kycDocumentService = kycDocumentService;
        this.customerService = customerService;
    }

    @PostMapping
    @Operation(summary = "Upload a KYC evidence document")
    public ResponseEntity<KycDocument> upload(@PathVariable String customerRef,
                                              @RequestParam("docType") String docType,
                                              @RequestParam("file") MultipartFile file,
                                              @AuthenticationPrincipal CurrentUser user)
            throws IOException {
        Customer customer = customerService.findByRef(customerRef)
                .orElseThrow(() -> new IllegalArgumentException("No such customer: " + customerRef));
        KycDocument saved = kycDocumentService.upload(customer.getId(), customerRef, docType,
                file.getOriginalFilename(), file.getContentType(), file.getBytes(),
                user != null ? user.getSubject() : "system");
        return ResponseEntity.ok(saved);
    }

    @PostMapping("/fetch")
    @Operation(summary = "Collect a document from an identity verification provider")
    public ResponseEntity<KycDocument> fetch(@PathVariable String customerRef,
                                            @Valid @RequestBody DocumentFetchRequest request,
                                            @AuthenticationPrincipal CurrentUser user)
            throws IOException {
        Customer customer = customerService.findByRef(customerRef)
                .orElseThrow(() -> new IllegalArgumentException("No such customer: " + customerRef));
        KycDocument saved = kycDocumentService.collectFromProvider(customer.getId(), customerRef,
                request.getDocType(), request.getSourceUrl(),
                user != null ? user.getSubject() : "system");
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    @Operation(summary = "List KYC evidence for a customer")
    public List<KycDocument> list(@PathVariable String customerRef) {
        Customer customer = customerService.findByRef(customerRef)
                .orElseThrow(() -> new IllegalArgumentException("No such customer: " + customerRef));
        return kycDocumentService.listForCustomer(customer.getId());
    }

    @GetMapping("/{documentId}/content")
    @Operation(summary = "Download a KYC evidence document")
    public ResponseEntity<Resource> content(@PathVariable String customerRef,
                                            @PathVariable Long documentId) throws IOException {
        KycDocument document = kycDocumentService.get(documentId);
        byte[] bytes = kycDocumentService.content(document);
        Resource resource = new ByteArrayResource(bytes);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + document.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
