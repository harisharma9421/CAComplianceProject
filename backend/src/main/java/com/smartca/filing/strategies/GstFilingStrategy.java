package com.smartca.filing.strategies;

import com.smartca.filing.FilingRequest;
import com.smartca.filing.FilingResult;
import com.smartca.filing.FilingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@Component
public class GstFilingStrategy implements FilingStrategy {

    @Override
    public String serviceCode() {
        return "GST_FILING";
    }

    @Override
    public boolean supports(String code) {
        if (code == null) return false;
        String c = code.toUpperCase(Locale.ROOT);
        return c.equals("GST_FILING") || c.equals("GSTR") || c.startsWith("GSTR_");
    }

    @Override
    public FilingResult file(FilingRequest r) {
        if (r.getGstin() == null || r.getGstin().isBlank()) {
            return FilingResult.builder()
                    .outcome(FilingResult.Outcome.FAILURE)
                    .errorMessage("GSTIN is required for GST filing")
                    .build();
        }
        // Mock ARN format: state code (first 2 of GSTIN) + YYMM + 10 alphanum
        String prefix = r.getGstin().substring(0, 2);
        String ym = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMM"));
        String suffix = shortToken(10);
        String arn = ("AA" + prefix + ym + suffix).toUpperCase(Locale.ROOT);
        log.info("GST filed: gstin={} arn={}", r.getGstin(), arn);
        return FilingResult.builder()
                .outcome(FilingResult.Outcome.SUCCESS)
                .acknowledgementId(arn)
                .referenceNumber("GST-" + shortToken(8))
                .message("Filed to GST system")
                .build();
    }

    static String shortToken(int len) {
        return UUID.randomUUID().toString().replace("-", "")
                .substring(0, len).toUpperCase(Locale.ROOT);
    }
}
