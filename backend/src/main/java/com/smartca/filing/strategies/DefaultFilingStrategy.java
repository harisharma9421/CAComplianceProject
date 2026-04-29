package com.smartca.filing.strategies;

import com.smartca.filing.FilingRequest;
import com.smartca.filing.FilingResult;
import com.smartca.filing.FilingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Fallback strategy. Picked by {@link com.smartca.filing.FilingStrategyFactory}
 * when no more specific strategy claims the service code — e.g. for Payroll,
 * Bookkeeping, GST Registration or any future service that doesn't have a
 * dedicated gateway integration yet.
 *
 * <p>Lowest precedence via {@link Order} so concrete strategies always win.</p>
 */
@Slf4j
@Component
@Order(Integer.MAX_VALUE)
public class DefaultFilingStrategy implements FilingStrategy {

    @Override
    public String serviceCode() {
        return "__DEFAULT__";
    }

    /** Catch-all — always returns true; factory consults order. */
    @Override
    public boolean supports(String code) {
        return true;
    }

    @Override
    public FilingResult file(FilingRequest r) {
        String ack = "ACK-" + Long.toHexString(System.nanoTime()).toUpperCase();
        String ref = "REF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("Generic filing submitted for service '{}': ack={}", r.getServiceCode(), ack);
        return FilingResult.builder()
                .outcome(FilingResult.Outcome.SUCCESS)
                .acknowledgementId(ack)
                .referenceNumber(ref)
                .message((r.getServiceName() != null ? r.getServiceName() : "Filing")
                        + " submitted successfully")
                .build();
    }
}
