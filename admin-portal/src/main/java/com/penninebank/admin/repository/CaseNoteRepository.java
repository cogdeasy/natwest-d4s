package com.penninebank.admin.repository;

import com.penninebank.admin.domain.CaseNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseNoteRepository extends JpaRepository<CaseNote, Long> {

    List<CaseNote> findByCustomerRefOrderByCreatedAtDesc(String customerRef);
}
