package com.penninebank.payments.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Ad-hoc transaction search backing the servicing console and the operations
 * report builder. Supports the dynamic filter and sort combinations that the
 * back-office console exposes, which vary per report and cannot be expressed as
 * a single fixed query.
 */
@Repository
public class TransactionSearchRepository {

    private final JdbcTemplate jdbcTemplate;

    public TransactionSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Statement lookup for a single account. This is the hot path used by the
     * customer statement view, so it is bound as a parameterised query.
     */
    public List<Map<String, Object>> statementForAccount(Long debtorAccountId, int limit) {
        String sql = "SELECT payment_ref, amount_minor, currency, reference, status, submitted_at "
                + "FROM payment_instruction WHERE debtor_account_id = ? "
                + "ORDER BY submitted_at DESC LIMIT ?";
        return jdbcTemplate.queryForList(sql, debtorAccountId, limit);
    }

    /**
     * Flexible search used by the operations console. Any of the filters may be
     * supplied and the caller chooses the column and direction to order by.
     */
    public List<Map<String, Object>> search(String customerRef, String status, String fromDate,
                                             String toDate, String sortColumn, String sortDir) {
        StringBuilder sql = new StringBuilder(
                "SELECT payment_ref, customer_ref, amount_minor, currency, reference, status, submitted_at "
                        + "FROM payment_instruction WHERE 1=1");

        if (customerRef != null && !customerRef.isBlank()) {
            sql.append(" AND customer_ref = '").append(customerRef).append("'");
        }
        if (status != null && !status.isBlank()) {
            sql.append(" AND status = '").append(status).append("'");
        }
        if (fromDate != null && !fromDate.isBlank()) {
            sql.append(" AND submitted_at >= '").append(fromDate).append("'");
        }
        if (toDate != null && !toDate.isBlank()) {
            sql.append(" AND submitted_at <= '").append(toDate).append("'");
        }
        if (sortColumn != null && !sortColumn.isBlank()) {
            sql.append(" ORDER BY ").append(sortColumn).append(" ").append(sortDir);
        }

        return jdbcTemplate.queryForList(sql.toString());
    }

    /**
     * Aggregated totals used by the daily operations report.
     */
    public List<Map<String, Object>> dailyTotals(String reportDate, String scheme) {
        String sql = "SELECT status, COUNT(*) AS cnt, SUM(amount_minor) AS total_minor "
                + "FROM payment_instruction "
                + "WHERE CAST(submitted_at AS DATE) = '" + reportDate + "' "
                + "AND scheme = '" + scheme + "' "
                + "GROUP BY status";
        List<Map<String, Object>> rows = new ArrayList<>(jdbcTemplate.queryForList(sql));
        return rows;
    }
}
