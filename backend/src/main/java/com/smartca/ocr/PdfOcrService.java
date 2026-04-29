package com.smartca.ocr;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
@Component
public class PdfOcrService implements OcrStrategy {

    @Override
    public boolean supports(String contentType, String filename) {
        if (contentType != null && contentType.toLowerCase().contains("pdf")) return true;
        return filename != null && filename.toLowerCase().endsWith(".pdf");
    }

    @Override
    public String extract(Path path) throws OcrException {
        try (PDDocument doc = Loader.loadPDF(Files.readAllBytes(path).clone())) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(doc);
            if (text == null || text.isBlank()) {
                // PDF with no text layer — we don't OCR scanned PDFs here. Surface a
                // clear error so the caller can retry with image strategy or flag for review.
                throw new OcrException("PDF contains no extractable text (scanned image?)");
            }
            return text;
        } catch (IOException e) {
            log.warn("PDF extraction failed for {}", path, e);
            throw new OcrException("Failed to read PDF: " + e.getMessage(), e);
        }
    }
}
