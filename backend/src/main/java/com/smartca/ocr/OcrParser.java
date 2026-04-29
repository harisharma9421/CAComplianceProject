package com.smartca.ocr;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns raw extracted text into structured fields we care about.
 *
 * <p>Conservative regex — if nothing matches, the field is left null rather
 * than guessed. The calling CA will correct or fill during verification.</p>
 */
@Component
public class OcrParser {

    // 5 upper letters, 4 digits, 1 upper letter
    private static final Pattern PAN =
            Pattern.compile("\\b([A-Z]{5}[0-9]{4}[A-Z])\\b");
    // 15 chars: 2 digit state, PAN (10), entity code, Z, checksum
    private static final Pattern GSTIN =
            Pattern.compile("\\b([0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][0-9A-Z]Z[0-9A-Z])\\b");
    // "Name: ..." or "Name of Applicant: ..."
    private static final Pattern NAME_LABEL =
            Pattern.compile("(?im)^\\s*(?:name(?:\\s+of\\s+(?:applicant|taxpayer|assessee))?)\\s*[:\\-]\\s*(.{2,80}?)\\s*$");
    // Amount / Total / Grand Total / Amount Payable — grabs the biggest-looking figure
    private static final Pattern AMOUNT_LABEL = Pattern.compile(
            "(?im)(?:total|grand\\s*total|amount(?:\\s+payable)?|invoice\\s+value|net\\s+amount)" +
                    "\\s*[:\\-]?\\s*(?:₹|rs\\.?|inr)?\\s*([0-9]{1,3}(?:[0-9,]*)(?:\\.[0-9]{1,2})?)"
    );
    // Fallback: any rupee amount
    private static final Pattern AMOUNT_RUPEE = Pattern.compile(
            "(?i)(?:₹|rs\\.?|inr)\\s*([0-9]{1,3}(?:[0-9,]*)(?:\\.[0-9]{1,2})?)"
    );

    public ParsedFields parse(String text) {
        ParsedFields out = new ParsedFields();
        if (text == null || text.isBlank()) return out;
        String norm = text.replace("\r", "\n").trim();
        out.rawText = norm;

        Matcher pan = PAN.matcher(norm.toUpperCase(Locale.ROOT));
        if (pan.find()) out.pan = pan.group(1);

        Matcher gst = GSTIN.matcher(norm.toUpperCase(Locale.ROOT));
        if (gst.find()) out.gstin = gst.group(1);

        Matcher nm = NAME_LABEL.matcher(norm);
        if (nm.find()) {
            String candidate = nm.group(1).trim();
            // Strip trailing punctuation/tokens that are obviously not a name.
            candidate = candidate.replaceAll("[\\s,\\-]+$", "");
            if (!candidate.isBlank()) out.name = candidate;
        }

        Double best = findAmount(AMOUNT_LABEL, norm);
        if (best == null) best = findAmount(AMOUNT_RUPEE, norm);
        out.amount = best;

        out.confidence = scoreConfidence(out);
        return out;
    }

    private Double findAmount(Pattern p, String text) {
        Matcher m = p.matcher(text);
        Double max = null;
        while (m.find()) {
            String raw = m.group(1).replace(",", "");
            try {
                double v = Double.parseDouble(raw);
                if (max == null || v > max) max = v;
            } catch (NumberFormatException ignore) { /* skip */ }
        }
        return max;
    }

    private double scoreConfidence(ParsedFields f) {
        int hit = 0;
        if (f.name != null) hit++;
        if (f.pan != null) hit++;
        if (f.gstin != null) hit++;
        if (f.amount != null) hit++;
        if (hit == 0) return 0.15;
        // Base 0.55, +0.1 per hit, capped at 0.97.
        return Math.min(0.97, 0.55 + 0.1 * hit);
    }

    @Data
    public static class ParsedFields {
        private String name;
        private String pan;
        private String gstin;
        private Double amount;
        private String rawText;
        private Double confidence;
    }
}
