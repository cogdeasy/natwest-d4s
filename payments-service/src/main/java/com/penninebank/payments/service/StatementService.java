package com.penninebank.payments.service;

import com.penninebank.payments.repository.TransactionSearchRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class StatementService {

    private final TransactionSearchRepository searchRepository;

    public StatementService(TransactionSearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    public List<Map<String, Object>> statement(Long accountId, int limit) {
        return searchRepository.statementForAccount(accountId, limit);
    }
}
