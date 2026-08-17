package com.penninebank.admin.service;

import com.penninebank.admin.domain.CaseNote;
import com.penninebank.admin.repository.CaseNoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CaseNoteService {

    private final CaseNoteRepository repository;

    public CaseNoteService(CaseNoteRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CaseNote add(String customerRef, String category, String body, String author) {
        CaseNote note = new CaseNote();
        note.setCustomerRef(customerRef);
        note.setCategory(category);
        note.setBody(body);
        note.setAuthor(author);
        return repository.save(note);
    }

    public List<CaseNote> forCustomer(String customerRef) {
        return repository.findByCustomerRefOrderByCreatedAtDesc(customerRef);
    }
}
