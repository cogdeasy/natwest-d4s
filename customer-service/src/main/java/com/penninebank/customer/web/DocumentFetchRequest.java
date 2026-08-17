package com.penninebank.customer.web;

import javax.validation.constraints.NotBlank;

public class DocumentFetchRequest {

    @NotBlank
    private String docType;

    @NotBlank
    private String sourceUrl;

    public String getDocType() {
        return docType;
    }

    public void setDocType(String docType) {
        this.docType = docType;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }
}
