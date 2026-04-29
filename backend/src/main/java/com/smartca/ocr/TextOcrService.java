package com.smartca.ocr;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Text/plain and fallback strategy. Uses Apache Tika to extract text from any
 * supported container (txt, csv, rtf, etc.).
 */
@Slf4j
@Component
public class TextOcrService implements OcrStrategy {

    private final Tika tika = new Tika();

    @Override
    public boolean supports(String contentType, String filename) {
        if (contentType != null) {
            String c = contentType.toLowerCase();
            if (c.startsWith("text/")) return true;
            if (c.contains("csv") || c.contains("json") || c.contains("xml")) return true;
        }
        if (filename != null) {
            String n = filename.toLowerCase();
            return n.endsWith(".txt") || n.endsWith(".csv") || n.endsWith(".log")
                    || n.endsWith(".json") || n.endsWith(".xml");
        }
        return false;
    }

    @Override
    public String extract(Path path) throws OcrException {
        try (InputStream in = Files.newInputStream(path)) {
            String text = tika.parseToString(in);
            if (text == null) throw new OcrException("Empty text extracted");
            return text;
        } catch (IOException | TikaException e) {
            log.warn("Text extraction failed for {}", path, e);
            throw new OcrException("Failed to read text: " + e.getMessage(), e);
        }
    }
}
