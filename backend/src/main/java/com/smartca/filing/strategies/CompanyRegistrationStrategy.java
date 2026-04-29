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
public class CompanyRegistrationStrategy implements FilingStrategy {

    @Override
    public String serviceCode() {
        return "COMPANY_REGISTRATION";
    }

    @Override
    public boolean supports(String code) {
        if (code == null) return false;
        String c = code.toUpperCase(Locale.ROOT);
        return c.equals("COMPANY_REGISTRATION") || c.equals("INCORPORATION")
                || c.equals("MCA_REGISTRATION") || c.equals("LLP_REGISTRATION");
    }

    @Override
    public FilingResult file(FilingRequest r) {
        // Mock CIN: U<industry 5d>MH<YYYY>PTC<6d> — a recognisable Indian CIN format.
        int year = LocalDate.now().getYear();
        String cin = "U74999MH" + year + "PTC" + numericToken(6);
        String srn = "SRN-" + GstFilingStrategy.shortToken(8);
        log.info("Company registration submitted: cin={} srn={}", cin, srn);
        return FilingResult.builder()
                .outcome(FilingResult.Outcome.SUCCESS)
                .acknowledgementId(cin)
                .referenceNumber(srn)
                .message("Registration under process — MCA SRN issued")
                .build();
    }

    private static String numericToken(int n) {
        StringBuilder sb = new StringBuilder(n);
        java.util.Random rnd = new java.util.Random();
        for (int i = 0; i < n; i++) sb.append(rnd.nextInt(10));
        return sb.toString();
    }
}
