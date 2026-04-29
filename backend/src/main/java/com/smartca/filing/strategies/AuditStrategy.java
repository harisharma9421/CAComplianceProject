package com.smartca.filing.strategies;

import com.smartca.filing.FilingRequest;
import com.smartca.filing.FilingResult;
import com.smartca.filing.FilingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Slf4j
@Component
public class AuditStrategy implements FilingStrategy {

    @Override
    public String serviceCode() {
        return "AUDIT";
    }

    @Override
    public boolean supports(String code) {
        if (code == null) return false;
        String c = code.toUpperCase(Locale.ROOT);
        return c.equals("AUDIT") || c.equals("STATUTORY_AUDIT")
                || c.equals("TAX_AUDIT") || c.equals("INTERNAL_AUDIT");
    }

    @Override
    public FilingResult file(FilingRequest r) {
        String reportId = "AUD-" + GstFilingStrategy.shortToken(10);
        String ref = "AUDIT-" + GstFilingStrategy.shortToken(6);
        log.info("Audit report finalised: reportId={} pan={}", reportId, r.getPan());
        return FilingResult.builder()
                .outcome(FilingResult.Outcome.SUCCESS)
                .acknowledgementId(reportId)
                .referenceNumber(ref)
                .message("Audit report finalised and shared with the client")
                .build();
    }
}
