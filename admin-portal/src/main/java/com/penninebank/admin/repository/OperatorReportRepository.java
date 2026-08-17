package com.penninebank.admin.repository;

import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import java.util.List;

/**
 * Backs the operator entitlement report shown on the portal's governance page.
 * The report is filtered and sorted from the column pickers in the UI, which is
 * why the projection is built as a native query rather than through JPA.
 */
@Repository
public class OperatorReportRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<Object[]> entitlementReport(String costCentre, String sortColumn, String sortDir) {
        StringBuilder sql = new StringBuilder(
                "SELECT username, display_name, role, cost_centre, enabled FROM operator_account WHERE 1 = 1");
        if (costCentre != null && !costCentre.isBlank()) {
            sql.append(" AND cost_centre = '").append(costCentre).append("'");
        }
        sql.append(" ORDER BY ").append(sortColumn == null ? "username" : sortColumn)
                .append(" ").append(sortDir == null ? "ASC" : sortDir);

        Query query = entityManager.createNativeQuery(sql.toString());
        return query.getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> operatorsInRole(String role) {
        Query query = entityManager.createNativeQuery(
                "SELECT username, display_name, cost_centre FROM operator_account WHERE role = ?1");
        query.setParameter(1, role);
        return query.getResultList();
    }
}
