package com.penninebank.payments.service;

import com.penninebank.common.audit.AuditLogger;
import com.penninebank.payments.domain.StandingOrder;
import com.penninebank.payments.repository.StandingOrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class StandingOrderService {

    private static final Logger log = LoggerFactory.getLogger(StandingOrderService.class);

    private final StandingOrderRepository repository;
    private final AuditLogger auditLogger;

    public StandingOrderService(StandingOrderRepository repository, AuditLogger auditLogger) {
        this.repository = repository;
        this.auditLogger = auditLogger;
    }

    public StandingOrder schedule(String customerRef, StandingOrder order) {
        order.setCustomerRef(customerRef);
        order.setActive(true);
        StandingOrder saved = repository.save(order);
        auditLogger.record(customerRef, "STANDING_ORDER_CREATED", customerRef,
                "payeeId=" + saved.getPayeeId() + " frequency=" + saved.getFrequency());
        return saved;
    }

    public List<StandingOrder> list(String customerRef) {
        return repository.findByCustomerRef(customerRef);
    }

    @Transactional
    @Scheduled(cron = "${payments.standing-orders.cron:0 0 2 * * *}")
    public void processDue() {
        LocalDate today = LocalDate.now();
        List<StandingOrder> due = repository.findByActiveTrueAndNextRunDateLessThanEqual(today);
        log.info("Processing {} standing orders due on or before {}", due.size(), today);
        for (StandingOrder order : due) {
            order.setNextRunDate(advance(order.getNextRunDate(), order.getFrequency()));
            if (order.getFinalRunDate() != null && order.getNextRunDate().isAfter(order.getFinalRunDate())) {
                order.setActive(false);
            }
            repository.save(order);
        }
    }

    private LocalDate advance(LocalDate from, String frequency) {
        switch (frequency == null ? "MONTHLY" : frequency.toUpperCase()) {
            case "WEEKLY":
                return from.plusWeeks(1);
            case "FORTNIGHTLY":
                return from.plusWeeks(2);
            case "QUARTERLY":
                return from.plusMonths(3);
            default:
                return from.plusMonths(1);
        }
    }
}
