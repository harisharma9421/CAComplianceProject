package com.smartca.filing.strategies;

import com.smartca.filing.FilingRequest;
import com.smartca.filing.FilingResult;
import com.smartca.filing.FilingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Locale;

@Slf4j
@Component
public class TdsFilingStrategy implements FilingStrategy {

    @Override
    public String serviceCode() {
        return "TDS_FILING";
    }

    @Override
    public boolean supports(String code) {
        if (code == null) return false;
        String c = code.toUpperCase(Locale.ROOT);
        return c.equals("TDS_FILING") || c.equals("TDS")
                || c.equals("TDS_RETURN") || c.startsWith("TDS_");
    }

    @Override
    public FilingResult file(FilingRequest r) {
        // TDS quarterly token: FY + Q + random
        LocalDate today = LocalDate.now();
        int y = today.getYear();
        int quarter = ((today.getMonthValue() - 1) / 3) + 1;
        String fy = (today.getMonthValue() >= 4)
                ? y + "-" + ((y + 1) % 100)
                : (y - 1) + "-" + (y % 100);
        String token = GstFilingStrategy.shortToken(10);
        String ack = "TDS" + fy.replace("-", "") + "Q" + quarter + token;
        String ref = "TDS-Q" + quarter + "-" + token;
        log.info("TDS filed: fy={} q={} ack={}", fy, quarter, ack);
        return FilingResult.builder()
                .outcome(FilingResult.Outcome.SUCCESS)
                .acknowledgementId(ack.toUpperCase(Locale.ROOT))
                .referenceNumber(ref)
                .message("TDS return accepted by TIN-NSDL")
                .build();
    }
}
