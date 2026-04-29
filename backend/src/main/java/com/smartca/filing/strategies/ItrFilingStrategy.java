package com.smartca.filing.strategies;

import com.smartca.filing.FilingRequest;
import com.smartca.filing.FilingResult;
import com.smartca.filing.FilingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Slf4j
@Component
public class ItrFilingStrategy implements FilingStrategy {

    @Override
    public String serviceCode() {
        return "INCOME_TAX_RETURN";
    }

    @Override
    public boolean supports(String code) {
        if (code == null) return false;
        String c = code.toUpperCase(Locale.ROOT);
        return c.equals("INCOME_TAX_RETURN") || c.equals("ITR")
                || c.startsWith("ITR_") || c.equals("INCOME_TAX");
    }

    @Override
    public FilingResult file(FilingRequest r) {
        if (r.getPan() == null || r.getPan().isBlank()) {
            return FilingResult.builder()
                    .outcome(FilingResult.Outcome.FAILURE)
                    .errorMessage("PAN is required for ITR filing")
                    .build();
        }
        String ymd = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // Mock ITR-V ack: PAN + date + 6-digit random — 14-digit overall "reference"
        String ack = r.getPan() + ymd + GstFilingStrategy.shortToken(6);
        String ref = "ITR-" + GstFilingStrategy.shortToken(10);
        log.info("ITR filed: pan={} ack={}", r.getPan(), ack);
        return FilingResult.builder()
                .outcome(FilingResult.Outcome.SUCCESS)
                .acknowledgementId(ack)
                .referenceNumber(ref)
                .message("ITR submitted successfully")
                .build();
    }
}
