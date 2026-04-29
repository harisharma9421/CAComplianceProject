package com.smartca.filing.strategies;

import com.smartca.filing.FilingRequest;
import com.smartca.filing.FilingResult;
import com.smartca.filing.FilingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Slf4j
@Component
public class FinancialAdvisoryStrategy implements FilingStrategy {

    @Override
    public String serviceCode() {
        return "FINANCIAL_ADVISORY";
    }

    @Override
    public boolean supports(String code) {
        if (code == null) return false;
        String c = code.toUpperCase(Locale.ROOT);
        return c.equals("FINANCIAL_ADVISORY") || c.equals("ADVISORY")
                || c.equals("FINANCIAL_PLANNING");
    }

    @Override
    public FilingResult file(FilingRequest r) {
        // Advisory isn't filed with a government system; we produce a note id
        // and mark the engagement as delivered.
        String ack = "ADV-NOTE-" + GstFilingStrategy.shortToken(8);
        String ref = "ADV-" + GstFilingStrategy.shortToken(6);
        log.info("Advisory note delivered: ack={}", ack);
        return FilingResult.builder()
                .outcome(FilingResult.Outcome.SUCCESS)
                .acknowledgementId(ack)
                .referenceNumber(ref)
                .message("Advisory note delivered to the client")
                .build();
    }
}
